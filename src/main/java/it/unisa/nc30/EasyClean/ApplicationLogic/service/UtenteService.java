package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UtenteService {

    /**
     * Crea un nuovo utente nel database.
     * @param utente L'oggetto Utente da salvare.
     */
    void createUtente(Utente utente);

    /**
     * Recupera un utente specifico in base al suo ID.
     * @param id L'ID dell'utente da cercare.
     * @return L'oggetto Utente trovato.
     */
    Utente getUtenteById(long id);
    /**
     * Verifica se un utente esiste nel database tramite il suo ID.
     * @param id L'ID dell'utente da verificare.
     * @throws EntityNotFoundException Se l'utente con l'ID specificato non esiste.
     */
    void existsById(long id) throws EntityNotFoundException;
    /**
     * Recupera un utente dal database tramite la sua email.
     * @param email L'email dell'utente da cercare.
     * @return Un Optional contenente l'oggetto Utente trovato, se presente.
     */
    Optional<Utente> getUtenteByEmail(String email);

    /**
     * Recupera tutti gli utenti presenti nel database.
     * @return Una lista di tutti gli utenti.
     */
    List<Utente> getAllUtenti();

    /**
     * Recupera una lista di riepiloghi degli utenti (DTO).
     * @return Una lista di oggetti UtenteSummaryDTO.
     */
    List<UtenteSummaryDTO> getAllUtenteSummaries();

    /**
     * Aggiorna i dati di un utente esistente nel database.
     * @param utente L'oggetto Utente con i nuovi dati da aggiornare.
     * @throws IllegalArgumentException Se l'utente è null o non ha un ID valido.
     * @throws EntityNotFoundException Se l'utente con l'ID specificato non esiste.
     */
    @Transactional
    void updateUtente(Utente utente);

    /**
     * Elimina un utente dal database tramite il suo ID.
     * @param id L'ID dell'utente da eliminare.
     */
    void deleteUtente(long id);
}