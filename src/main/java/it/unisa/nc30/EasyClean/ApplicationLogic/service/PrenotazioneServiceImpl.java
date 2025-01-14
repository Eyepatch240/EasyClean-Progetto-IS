package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.StorageLogic.model.*;
import it.unisa.nc30.EasyClean.StorageLogic.repo.PrenotazioneRepository;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.*;

@Service
@AllArgsConstructor
public class PrenotazioneServiceImpl implements PrenotazioneService {
    private final PrenotazioneRepository repo;
    private final UtenteService utenteService;
    private final IndirizzoService indirizzoService;
    private final DipendenteService dipendenteService;

    private static final Logger logger = LoggerFactory.getLogger(PrenotazioneServiceImpl.class);

    @Transactional
    @Override
    public Prenotazione creazionePrenotazione(PrenotazioneRequest prenotazioneRequest) {
        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        long userId = userPrincipal.getUserID();

        // Recupera l'utente autenticato
        Utente utente = utenteService.getUtenteById(userId);
        if (utente == null)
            throw new EntityNotFoundException("Utente con ID " + userId + " non trovato");

        // Crea la prenotazione
        Prenotazione prenotazione = mapToPrenotazione(prenotazioneRequest);

        // Gestione dell'indirizzo
        Indirizzo indirizzoValido =
                prenotazioneRequest.getIndirizzo() == null ? utente.getIndirizzo() : prenotazioneRequest.getIndirizzo();
        Indirizzo indirizzoNuovo = new Indirizzo();
        indirizzoNuovo.setProvincia(indirizzoValido.getProvincia());
        indirizzoNuovo.setCitta(indirizzoValido.getCitta());
        indirizzoNuovo.setVia(indirizzoValido.getVia());

        // Trova dipendenti disponibili
        List<Dipendente> dipendentiDisponibili = dipendenteService.getAvailableDipendenti(
                indirizzoValido.getProvincia().name(),
                prenotazione.getDataEOra(),
                prenotazione.getDurata()
        );

        if (dipendentiDisponibili.isEmpty()) {
            throw new IllegalStateException("Nessun dipendente disponibile per la data e l'ora selezionate.");
        }

        // Salva il nuovo indirizzo
        indirizzoService.createIndirizzo(indirizzoNuovo);

        // Imposta l'indirizzo, il dipendente e l'utente nella prenotazione
        prenotazione.setIndirizzo(indirizzoNuovo);
        prenotazione.setDipendente(dipendentiDisponibili.getFirst());
        prenotazione.setUtente(utente);
        prenotazione.setCadenza(prenotazioneRequest.getCadenza());

        prenotazione.setProdotti(prenotazioneRequest.getProdotti());
        // Imposta lo stato e il costo della prenotazione
        prenotazione.setStato(Stato.IN_ATTESA);
        boolean prodotti = prenotazioneRequest.getCadenza().equals(Cadenza.UNA_TANTUM) ? prenotazioneRequest.getProdotti() : false;
        prenotazione.setProdotti(prodotti);

        prenotazione.setCosto(BigDecimal.valueOf(prodotti ? 5 : 0).add(BigDecimal.TEN.multiply(BigDecimal.valueOf(prenotazioneRequest.getDurata()))));

        // Salva la prenotazione
        repo.save(prenotazione);

        // Aggiungi la prenotazione al dipendente e all'utente
        dipendentiDisponibili.getFirst().getPrenotazioni().add(prenotazione);
        utente.getPrenotazioni().add(prenotazione);

        return prenotazione;
    }

    @Override
    public List<PrenotazioneRequest> getAllPrenotazioniByUser() {

        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene l'utente principale dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Imposta l'ID dell'oggetto utente con quello dell'utente autenticato
        long id = userPrincipal.getUserID();

        List<Prenotazione> prenotazioni = repo.findAllByUtenteId(id);


        return mapToPrenotazioneRequest(prenotazioni);
    }

    @Override
    public Prenotazione getPrenotazione(long id) throws AccessDeniedException {

        Prenotazione prenotazione = repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Prenotazione con ID " + id + " non trovata"));

        isPrenotazioneEditable(prenotazione);

        return prenotazione;

    }

    @Override
    public List<PrenotazioneRequest> getAllPrenotazioni() {
        return mapToPrenotazioneRequest(repo.findAll());
    }

    public List<Boolean> getAvailableDates(String provincia, LocalDateTime dataEOra, int durata) {

        ArrayList<Boolean> availableSlots = new ArrayList<>(Collections.nCopies(11, false));
        dataEOra = dataEOra.withHour(8).withMinute(0);

        for (int i = 0; i < 11; i++) {
            boolean verdict = repo.findAvailableSlots(provincia, dataEOra, durata) == 1;
            availableSlots.set(i, verdict);
            dataEOra = dataEOra.plusHours(1);
        }

        return availableSlots;

    }

    @Transactional
    @Override
    public void updatePrenotazione(long id, PrenotazioneRequest prenotazioneRequest) throws AccessDeniedException {
        // Log the start of the method
        logger.info("Starting updatePrenotazione for ID: {}", id);

        // Validate input
        if (prenotazioneRequest == null || id == 0) {
            logger.error("Invalid input: prenotazioneRequest or ID is null");
            throw new IllegalArgumentException("La prenotazione o l'ID della prenotazione non può essere null");
        }

        // Fetch the existing prenotazione
        Prenotazione existingPrenotazione = repo.findById(id)
                .orElseThrow(() -> {
                    logger.error("Prenotazione with ID {} not found", id);
                    return new EntityNotFoundException("Prenotazione con ID " + id + " non trovata");
                });

        // Log the existing prenotazione
        logger.info("Existing Prenotazione: ID={}, DataEOra={}, Durata={}, Provincia={}",
                existingPrenotazione.getId(),
                existingPrenotazione.getDataEOra(),
                existingPrenotazione.getDurata(),
                existingPrenotazione.getIndirizzo().getProvincia().name());

        // Check if the prenotazione is editable
        isPrenotazioneEditable(existingPrenotazione);

        // Handle date/time updates based on cadenza
        if (prenotazioneRequest.getDataEOra() != null) {
            logger.info("Updating DataEOra for Prenotazione ID: {}", existingPrenotazione.getId());

            if (existingPrenotazione.getCadenza() != Cadenza.UNA_TANTUM) {
                LocalDateTime existingDateTime = existingPrenotazione.getDataEOra();
                LocalDateTime newDateTime = prenotazioneRequest.getDataEOra();

                if (!existingDateTime.toLocalDate().equals(newDateTime.toLocalDate())) {
                    logger.error("Cannot change date for Prenotazione with cadenza diversa da UNA_TANTUM");
                    throw new IllegalArgumentException("Non è possibile modificare la data per prenotazioni con cadenza diversa da UNA_TANTUM");
                }

                existingPrenotazione.setDataEOra(LocalDateTime.of(
                        existingDateTime.toLocalDate(),
                        newDateTime.toLocalTime()
                ));
            } else {
                existingPrenotazione.setDataEOra(prenotazioneRequest.getDataEOra());
            }

            // Log the updated DataEOra
            logger.info("Updated DataEOra for Prenotazione ID: {}", existingPrenotazione.getDataEOra());
        }

        // Handle indirizzo updates
        Optional.ofNullable(prenotazioneRequest.getIndirizzo())
                .ifPresent(newIndirizzo -> {
                    logger.info("Updating Indirizzo for Prenotazione ID: {}", existingPrenotazione.getId());

                    Indirizzo indirizzo = existingPrenotazione.getIndirizzo();
                    indirizzo.setVia(Optional.ofNullable(newIndirizzo.getVia()).filter(via -> !via.isBlank()).orElse(indirizzo.getVia()));
                    indirizzo.setCitta(Optional.ofNullable(newIndirizzo.getCitta()).filter(citta -> !citta.isBlank()).orElse(indirizzo.getCitta()));
                    indirizzo.setProvincia(Optional.ofNullable(newIndirizzo.getProvincia()).orElse(indirizzo.getProvincia()));
                    existingPrenotazione.setIndirizzo(indirizzo);

                    // Log the updated Indirizzo
                    logger.info("Updated Indirizzo for Prenotazione ID: {}", existingPrenotazione.getIndirizzo());
                });

        // Fetch available workers
        String provincia = existingPrenotazione.getIndirizzo().getProvincia().name();
        LocalDateTime dataEOra = existingPrenotazione.getDataEOra();
        int durata = existingPrenotazione.getDurata();

        // Log the parameters being passed to getAvailableDipendenti
        logger.info("Fetching available workers for Provincia: {}, DataEOra: {}, Durata: {}", provincia, LocalDateTime.of(2025, 01, 20, 12, 0, 0), durata);

        List<Dipendente> dipendentiDisponibili = dipendenteService.getAvailableDipendenti("MILANO",LocalDateTime.of(2025, 01, 20, 12, 0, 0), 1);

        // Log the result of getAvailableDipendenti
        logger.info("Found {} available workers", dipendentiDisponibili.size());

        if (dipendentiDisponibili.isEmpty()) {
            logger.error("No available workers for Provincia: {}, DataEOra: {}, Durata: {}", provincia, dataEOra, durata);
            throw new IllegalStateException("Nessun dipendente disponibile per l'orario richiesto "
                    + existingPrenotazione.getDataEOra() + " " + existingPrenotazione.getDurata()
                    + " " + existingPrenotazione.getIndirizzo().getProvincia().name());
        }

        // Check if the existing dipendente is still available
        if (!dipendentiDisponibili.contains(existingPrenotazione.getDipendente())) {
            logger.info("Reassigning dipendente for Prenotazione ID: {}", existingPrenotazione.getId());
            existingPrenotazione.setDipendente(dipendentiDisponibili.getFirst());
        }

        // Save the updated prenotazione
        repo.save(existingPrenotazione);
        logger.info("Successfully updated Prenotazione ID: {}", existingPrenotazione.getId());
    }

    @Override
    public void cancelPrenotazione(long id) throws AccessDeniedException {
        try {
            // Step 1: Retrieve the Prenotazione
            Prenotazione prenotazione = repo.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Prenotazione con ID " + id + " non trovata"));
            logger.debug("Retrieved Prenotazione: {}", prenotazione.getId());

            // Step 2: Check if the Prenotazione is editable
            isPrenotazioneEditable(prenotazione);

            // Step 3: Update the Prenotazione status to ANNULLATA
            prenotazione.setStato(Stato.ANNULLATA);
            logger.debug("Updated Prenotazione status to ANNULLATA: {}", prenotazione.getId());

            // Step 4: Save the updated Prenotazione
            repo.save(prenotazione);
            logger.debug("Prenotazione saved: {}", prenotazione.getId());
        } catch (EntityNotFoundException e) {
            logger.error("Prenotazione non trovata: {}", e.getMessage(), e);
            throw e;
        } catch (AccessDeniedException e) {
            logger.error("Accesso negato: {}", e.getMessage(), e);
            throw e;
        } catch (IllegalStateException e) {
            logger.error("Errore imprevisto durante l'annullamento della prenotazione: {}", e.getMessage(), e);
            throw new AccessDeniedException("Errore imprevisto durante l'annullamento della prenotazione: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Errore imprevisto durante l'annullamento della prenotazione: {}", e.getMessage(), e);
            throw new RuntimeException("Errore imprevisto durante l'annullamento della prenotazione: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletePrenotazione(long id) {
        repo.deleteById(id);
    }

    private void isPrenotazioneEditable(Prenotazione prenotazione) throws AccessDeniedException {

        if (LocalDateTime.now().isAfter(prenotazione.getDataEOra().minusHours(24))) {
            throw new IllegalStateException("E' troppo tardi per applicare cambiamenti alla prenotazione.");
        }

        if (prenotazione.getStato() == Stato.CONCLUSA || prenotazione.getStato() == Stato.ANNULLATA) {
            throw new IllegalStateException("Non possono essere modificati i valori.");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        if (!(userPrincipal.getUtente().isAdmin())) {
            if (!(prenotazione.getUtente().getId() == userPrincipal.getUserID()))
                throw new AccessDeniedException("Non hai i permessi per applicare cambiamenti alla prenotazione.");
        }

    }

    @Transactional
    public int createRecurrence(Prenotazione prenotazione) {

        // Gestione dell'indirizzo
        Indirizzo vecchio = prenotazione.getIndirizzo();
        Indirizzo indirizzoNuovo = Indirizzo.builder()
                .citta(vecchio.getCitta())
                .via(vecchio.getVia())
                .provincia(vecchio.getProvincia())
                .build();

        // Trova dipendenti disponibili

    LocalDateTime startData = prenotazione.getDataEOra();
    LocalDateTime now = LocalDateTime.now();

    // Set the time of 'now' to match the time of 'startData'
    LocalDateTime newDateTime = now.withHour(startData.getHour())
                                    .withMinute(startData.getMinute())
                                    .withSecond(startData.getSecond())
                                    .withNano(startData.getNano())
                                    .plusDays(2);

        int postponeDays = 0;
        List<Dipendente> dipendentiDisponibili = new ArrayList<>();
        while (dipendentiDisponibili.isEmpty()) {
            if(postponeDays > 7) {
                return postponeDays;
            }
            dipendentiDisponibili = dipendenteService.getAvailableDipendenti(
                    indirizzoNuovo.getProvincia().name(),
                    newDateTime,
                    prenotazione.getDurata()
            );
            if (dipendentiDisponibili.isEmpty()) {
                startData = startData.plusDays(1);
            }
            postponeDays++;
        }

        long userId = prenotazione.getUtente().getId();

        // Recupera l'utente
        Utente utente = utenteService.getUtenteById(userId);

        // Imposta l'indirizzo, il dipendente e l'utente nella prenotazione
        Prenotazione prenotazioneRicorrente = Prenotazione.builder()
                .cadenza(prenotazione.getCadenza())
                .costo(prenotazione.getCosto())
                .dataEOra(newDateTime)
                .durata(prenotazione.getDurata())
                .prodotti(prenotazione.getProdotti())
                .dipendente(dipendentiDisponibili.getFirst())
                .indirizzo(indirizzoNuovo)
                .utente(utente)
                .stato(Stato.IN_ATTESA)
                .pagamento(prenotazione.getPagamento())
                .build();

        // Salva il nuovo indirizzo
        indirizzoService.createIndirizzo(indirizzoNuovo);


        // Salva la prenotazione
        repo.save(prenotazioneRicorrente);

        // Aggiungi la prenotazione al dipendente e all'utente
        dipendentiDisponibili.getFirst().getPrenotazioni().add(prenotazioneRicorrente);
        prenotazione.getUtente().getPrenotazioni().add(prenotazioneRicorrente);

        return postponeDays;
    }

    @Transactional
    @Scheduled(zone = "Europe/Rome", cron = "0 0 8-18 * * *")//TODO: confermare intervallo 8 18
    public void statusUpdaterScheduled() {
        statusUpdater(false);
    }


    protected void statusUpdater(boolean force) {

        LocalDateTime start;
        LocalDateTime end;
        if (!force) {
            start = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
            end = start.plusHours(1);
        } else {//TODO: questo serve per recuperare le ore del giorno eventualmente non prese, però non c'è modo di recuperare le ore  passate, o meglio c'è ma  è costoso è complicato, con lo sturtup a fine file
            start = LocalDateTime.now().withHour(8).withMinute(0).withSecond(0).withNano(0);
            end = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }

        // Recupera tutte le prenotazioni che iniziano domani e hanno una ricorrenza
        Set<Prenotazione> prenotazioneToRecurrence = new HashSet<>(repo.findByDataEOraPlusDurataBetween(start, end));
        for (Prenotazione prenotazione : prenotazioneToRecurrence) {
            switch (prenotazione.getStato()) {
                case IN_ATTESA:
                    prenotazione.setStato(Stato.IN_CORSO);
                    repo.save(prenotazione);
                    break;
                case IN_CORSO:
                    prenotazione.setStato(Stato.CONCLUSA);
                    break;
            }
        }

    }

    protected Prenotazione mapToPrenotazione(@NotNull PrenotazioneRequest prenotazioneRequest) {
        Prenotazione prenotazione = new Prenotazione();
        prenotazione.setId(prenotazioneRequest.getId());
        prenotazione.setDataEOra(prenotazioneRequest.getDataEOra());
        prenotazione.setDurata(prenotazioneRequest.getDurata());
        prenotazione.setCadenza(prenotazioneRequest.getCadenza());
        prenotazione.setStato(prenotazioneRequest.getStato());
        prenotazione.setProdotti(prenotazioneRequest.getProdotti());
        prenotazione.setIndirizzo(prenotazioneRequest.getIndirizzo());
        return prenotazione;
    }

    protected PrenotazioneRequest mapToPrenotazioneRequest(@NotNull Prenotazione prenotazione) {
        PrenotazioneRequest prenotazioneRequest = new PrenotazioneRequest();
        prenotazioneRequest.setId(prenotazione.getId());
        prenotazioneRequest.setDataEOra(prenotazione.getDataEOra());
        prenotazioneRequest.setDurata(prenotazione.getDurata());
        prenotazioneRequest.setCadenza(prenotazione.getCadenza());
        prenotazioneRequest.setStato(prenotazione.getStato());
        prenotazioneRequest.setProdotti(prenotazione.getProdotti());
        prenotazioneRequest.setIndirizzo(prenotazione.getIndirizzo());
        return prenotazioneRequest;
    }

    protected List<PrenotazioneRequest> mapToPrenotazioneRequest(@NotNull Collection<Prenotazione> prenotazioni) {
        List<PrenotazioneRequest> prenotazioneRequests = new ArrayList<>();
        for (Prenotazione prenotazione : prenotazioni) {
            prenotazioneRequests.add(mapToPrenotazioneRequest(prenotazione));
        }
        return prenotazioneRequests;
    }
}
