package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.model.*;
import it.unisa.nc30.EasyClean.repo.PrenotazioneRepository;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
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
    private final UtenteServiceImpl utenteService;
    private final IndirizzoServiceImpl indirizzoService;
    private final DipendenteServiceImpl dipendenteService;

@Transactional
@Override
public void creazionePrenotazione(PrenotazioneRequest prenotazioneRequest) {
    // Recupera l'autenticazione corrente dal contesto di sicurezza
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
    long userId = userPrincipal.getUserID();

    // Recupera l'utente autenticato
    Utente utente = utenteService.getUtenteById(userId);
    if(utente == null)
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
    List<Dipendente> dipendentiDisponibili = dipendenteService.getAvailableDipendenti (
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

    // Imposta lo stato e il costo della prenotazione
    prenotazione.setStato(Stato.IN_ATTESA);
    prenotazione.setCosto(BigDecimal.valueOf(prenotazioneRequest.getDurata() * 10));

    // Salva la prenotazione
    repo.save(prenotazione);

    // Aggiungi la prenotazione al dipendente e all'utente
    dipendentiDisponibili.getFirst().getPrenotazioni().add(prenotazione);
    utente.getPrenotazioni().add(prenotazione);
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

    public List<Boolean> getAvailableDates(LocalDateTime dataEOra, int durata) {


        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene l'utente principale dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Imposta l'ID dell'oggetto utente con quello dell'utente autenticato
        Utente utente = userPrincipal.getUtente();


        ArrayList<Boolean> availableSlots = new ArrayList<>(Collections.nCopies(11, false));
        dataEOra = dataEOra.withHour(8).withMinute(0);


        for (int i = 0; i < 11; i++) {
            boolean verdict = repo.findAvailableSlots(utente.getIndirizzo().getProvincia().name(), dataEOra, durata) == 1;
            availableSlots.set(i, verdict);
            dataEOra = dataEOra.plusHours(1);
        }

        return availableSlots;
    }

    //Todo: da raffinare, tocca fare admin, altrimenti non cambiano mai di stato
    @Transactional
    @Override
    public void updatePrenotazione(long id, PrenotazioneRequest prenotazioneRequest) throws AccessDeniedException {

        if (prenotazioneRequest == null || id == 0) {
            throw new IllegalArgumentException("La prenotazione o l'ID della prenotazione non può essere null");
        }

        Prenotazione existingPrenotazione = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Prenotazione con ID " + id + " non trovata"));

        isPrenotazioneEditable(existingPrenotazione);

        Optional.ofNullable(prenotazioneRequest.getDataEOra())
                .ifPresent(existingPrenotazione::setDataEOra);

        Optional.of(prenotazioneRequest.getDurata())
                .ifPresent(existingPrenotazione::setDurata);

        Optional.ofNullable(prenotazioneRequest.getStato())
                .ifPresent(existingPrenotazione::setStato);

        //Todo: pulisci indirizzi morti, senza collegamenti
        Optional.ofNullable(prenotazioneRequest.getIndirizzo())
                .ifPresent(newIndirizzo -> {
                    Indirizzo indirizzo = existingPrenotazione.getIndirizzo();
                    indirizzo.setVia(Optional.ofNullable(newIndirizzo.getVia()).filter(via -> !via.isBlank()).orElse(indirizzo.getVia()));
                    indirizzo.setCitta(Optional.ofNullable(newIndirizzo.getCitta()).filter(citta -> !citta.isBlank()).orElse(indirizzo.getCitta()));
                    indirizzo.setProvincia(Optional.ofNullable(newIndirizzo.getProvincia()).orElse(indirizzo.getProvincia()));
                    existingPrenotazione.setIndirizzo(indirizzo);
                });

        repo.save(existingPrenotazione);
    }

    @Override
    public void cancelPrenotazione(long id) throws AccessDeniedException {
        Prenotazione prenotazione = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Prenotazione con ID " + id + " non trovata"));

        isPrenotazioneEditable(prenotazione);

        prenotazione.setStato(Stato.ANNULLATA);
    }

    @Override
    public void deletePrenotazione(long id) {
        repo.deleteById(id);
    }

    private void isPrenotazioneEditable(Prenotazione prenotazione) throws AccessDeniedException {

        if (LocalDateTime.now().isAfter(prenotazione.getDataEOra().minusHours(24))) {
            throw new IllegalStateException("E' troppo tardi per applicare cambiamenti alla prenotazione.");
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        if (!(userPrincipal.getUtente().isAdmin())) {
            if (!(prenotazione.getUtente().getId() == userPrincipal.getUserID()))
                throw new AccessDeniedException("Non hai i permessi per applicare cambiamenti alla prenotazione.");
        }

    }

    private Prenotazione mapToPrenotazione(@NotNull PrenotazioneRequest prenotazioneRequest) {
        Prenotazione prenotazione = new Prenotazione();
        prenotazione.setId(prenotazioneRequest.getId());
        prenotazione.setDataEOra(prenotazioneRequest.getDataEOra());
        prenotazione.setDurata(prenotazioneRequest.getDurata());
        prenotazione.setCadenza(prenotazioneRequest.getCadenza());
        prenotazione.setStato(prenotazioneRequest.getStato());
        prenotazione.setProdotti(prenotazioneRequest.getProdotti());
        return prenotazione;
    }

    private PrenotazioneRequest mapToPrenotazioneRequest(@NotNull Prenotazione prenotazione) {
        PrenotazioneRequest prenotazioneRequest = new PrenotazioneRequest();
        prenotazioneRequest.setId(prenotazione.getId());
        prenotazioneRequest.setDataEOra(prenotazione.getDataEOra());
        prenotazioneRequest.setDurata(prenotazione.getDurata());
        prenotazioneRequest.setCadenza(prenotazione.getCadenza());
        prenotazioneRequest.setStato(prenotazione.getStato());
        prenotazioneRequest.setProdotti(prenotazione.getProdotti());
        return prenotazioneRequest;
    }

    private List<PrenotazioneRequest> mapToPrenotazioneRequest(@NotNull Collection<Prenotazione> prenotazioni) {
        List<PrenotazioneRequest> prenotazioneRequests = new ArrayList<>();
        for (Prenotazione prenotazione : prenotazioni) {
            prenotazioneRequests.add(mapToPrenotazioneRequest(prenotazione));
        }
        return prenotazioneRequests;
    }

}
