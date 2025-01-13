package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class UtenteServiceImpl implements UtenteService {

    private final UtenteRepository repo; // Repository per le operazioni CRUD sugli utenti
    private final PasswordEncoder passwordEncoder; // Codificatore di password per la sicurezza

    /**
     * Crea un nuovo utente nel database.
     * @param utente L'oggetto Utente da salvare.
     */
    public void createUtente(Utente utente) {
        repo.save(utente);
    }

    /**
     * Recupera un utente dal database tramite il suo ID.
     * @param id L'ID dell'utente da cercare.
     * @return L'oggetto Utente trovato o null se non esiste.
     */
    public Utente getUtenteById(long id) {
        return repo.findById(id).orElse(null);
    }

    public void existsById(long id) throws EntityNotFoundException {
        if(!repo.existsById(id)) {
            throw new EntityNotFoundException("Nessun utente con l'id " + id + " trovato.");
        }
    }

    /**
     * Recupera un utente dal database tramite la sua email.
     * @param email L'email dell'utente da cercare.
     * @return Un Optional contenente l'oggetto Utente trovato, se presente.
     */
    public Optional<Utente> getUtenteByEmail(String email) {
        return repo.findByEmail(email);
    }

    /**
     * Recupera tutti gli utenti presenti nel database.
     * @return Una lista di tutti gli utenti.
     */
    public List<Utente> getAllUtenti() {
        return repo.findAll();
    }

    public List<UtenteSummaryDTO> getAllUtenteSummaries() {return repo.findAllUtenteSummaries();}

    /**
     * Aggiorna i dati di un utente esistente nel database.
     * @param utente L'oggetto Utente con i nuovi dati da aggiornare.
     * @throws IllegalArgumentException Se l'utente è null o non ha un ID valido.
     * @throws EntityNotFoundException Se l'utente con l'ID specificato non esiste.
     */
    @Transactional
    public void updateUtente(Utente utente) {
        if (utente == null || utente.getId() == 0) {
            throw new IllegalArgumentException("L'utente non può essere null");
        }

        // Aggiornamento con lambda
        repo.findById(utente.getId()).ifPresentOrElse(existingUser -> {
            // Validazione e aggiornamento dei campi
            Optional.ofNullable(utente.getNome())
                    .filter(nome -> !nome.isBlank())
                    .ifPresent(existingUser::setNome);

            Optional.ofNullable(utente.getCognome())
                    .filter(cognome -> !cognome.isBlank())
                    .ifPresent(existingUser::setCognome);

            Optional.ofNullable(utente.getPassword())
                    .filter(password -> !password.isBlank())
                    .ifPresent(existingUser::setPassword);

            Optional.ofNullable(utente.getCellulare())
                    .filter(cellulare -> !cellulare.isBlank())
                    .ifPresent(existingUser::setCellulare);

        // Aggiorna il campo indirizzo se fornito
             Optional.ofNullable(utente.getIndirizzo())
                .ifPresent(newIndirizzo -> {
                    Indirizzo existingIndirizzo = existingUser.getIndirizzo();

                    // Update via only if provided
                    Optional.ofNullable(newIndirizzo.getVia())
                            .filter(via -> !via.isBlank())
                            .ifPresent(existingIndirizzo::setVia);

                    // Update citta only if provided
                    Optional.ofNullable(newIndirizzo.getCitta())
                            .filter(citta -> !citta.isBlank())
                            .ifPresent(existingIndirizzo::setCitta);

                    // Update provincia only if provided
                    Optional.ofNullable(newIndirizzo.getProvincia())
                            .ifPresent(existingIndirizzo::setProvincia);
                });
        }, () -> {
            throw new EntityNotFoundException("Utente con ID " + utente.getId() + " non trovato");
        });
    }

    /**
     * Elimina un utente dal database tramite il suo ID.
     * @param id L'ID dell'utente da eliminare.
     */
    public void deleteUtente(long id) {
        repo.deleteById(id);
    }

}