package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UtenteService {

    // Crea un nuovo utente nel sistema.
    void createUtente(Utente utente);

    // Recupera un utente specifico in base al suo ID.
    Utente getUtenteById(long id);

    // Controlla se l'utente esiste o meno.
    void existsById(long id) throws EntityNotFoundException;

    // Recupera un utente specifico in base alla sua email. Restituisce un Optional per gestire il caso in cui l'utente non esista.
    Optional<Utente> getUtenteByEmail(String email);

    // Recupera una lista di tutti gli utenti presenti nel sistema.
    List<Utente> getAllUtenti();

    // Recupera una lista di riepiloghi degli utenti (DTO).
    List<UtenteSummaryDTO> getAllUtenteSummaries();

    // Aggiorna le informazioni di un utente esistente. L'operazione è transazionale.
    @Transactional
    void updateUtente(Utente utente);

    // Elimina un utente specifico in base al suo ID.
    void deleteUtente(long id);
}