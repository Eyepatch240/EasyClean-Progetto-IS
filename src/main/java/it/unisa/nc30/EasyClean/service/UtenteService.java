package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.model.Utente;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UtenteService {

    // Crea un nuovo utente nel sistema.
    public void createUtente(Utente utente);

    // Controlla se l'utente esiste o meno.
    public void existsById(long id) throws EntityNotFoundException;

    // Recupera un utente specifico in base al suo ID.
    public Utente getUtenteById(long id);

    // Recupera un utente specifico in base alla sua email. Restituisce un Optional per gestire il caso in cui l'utente non esista.
    public Optional<Utente> getUtenteByEmail(String email);

    // Recupera una lista di tutti gli utenti presenti nel sistema.
    public List<Utente> getAllUtenti();

    public List<UtenteSummaryDTO> getAllUtenteSummaries();

    // Aggiorna le informazioni di un utente esistente. L'operazione è transazionale.
    @Transactional
    public void updateUtente(Utente utente);

    // Elimina un utente specifico in base al suo ID.
    public void deleteUtente(long id);

}