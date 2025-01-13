package it.unisa.nc30.EasyClean.StorageLogic.repo;

import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtenteRepository extends JpaRepository<Utente, Long> {
/**
 * Trova un utente per email.
 *
 * @param email l'email dell'utente da trovare
 * @return un Optional contenente l'utente se trovato, altrimenti un Optional vuoto
 */
Optional<Utente> findByEmail(String email);

/**
 * Trova un utente per ID.
 *
 * @param id l'ID dell'utente da trovare
 * @return un Optional contenente l'utente se trovato, altrimenti un Optional vuoto
 */
Optional<Utente> findById(long id);

/**
 * Recupera un riepilogo di tutti gli utenti.
 *
 * @return una lista di oggetti UtenteSummaryDTO contenenti i dettagli di riepilogo di tutti gli utenti
 */
@Query("SELECT new it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO(u.id, u.email, u.nome, u.cognome) FROM Utente u")
List<UtenteSummaryDTO> findAllUtenteSummaries();
}
