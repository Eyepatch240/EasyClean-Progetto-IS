package it.unisa.nc30.EasyClean.repo;


import it.unisa.nc30.EasyClean.model.Cadenza;
import it.unisa.nc30.EasyClean.model.Prenotazione;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface PrenotazioneRepository extends JpaRepository<Prenotazione, Long> {
    /**
     * Recupera tutte le prenotazioni di un utente specifico ordinate per data e ora in ordine decrescente.
     *
     * @param id l'ID dell'utente di cui recuperare le prenotazioni
     * @return una lista di oggetti Prenotazione appartenenti all'utente specificato
     */
    @Query("SELECT p FROM Prenotazione p WHERE p.utente.id = ?1 ORDER BY p.dataEOra DESC")
    List<Prenotazione> findAllByUtenteId(long id);
//Todo: sarebbe bello creare un  service solo prenotazione e un sistema che arricchisce

    /**
     * Verifica la disponibilità di un dipendente in una determinata provincia, data e ora.
     * La query seleziona i dipendenti che non hanno prenotazioni in corso o in attesa
     * per la data e l'ora specificate e con una durata inferiore o uguale a quella fornita.
     *
     * @param provincia la provincia in cui cercare i dipendenti disponibili
     * @param dataEOra  la data e l'ora per cui verificare la disponibilità
     * @param durata    la durata massima della prenotazione
     * @return true se esiste almeno un dipendente disponibile, altrimenti false
     */
    @Query(
            value = "SELECT CASE WHEN EXISTS ( " +
                    "SELECT 1 " +
                    "FROM Dipendente d " +
                    "JOIN Indirizzo i ON d.indirizzo_id = i.id " +
                    "WHERE i.provincia = :provincia " +
                    "AND NOT EXISTS ( " +
                    "SELECT 1 " +
                    "FROM Prenotazione p " +
                    "WHERE p.dipendente_id = d.id " +
                    "AND ( " +
                    "(p.dataEOra < DATE_ADD(:dataEOra, INTERVAL :durata HOUR)) " +
                    "AND (DATE_ADD(p.dataEOra, INTERVAL p.durata HOUR) > :dataEOra) " +
                    ") " +
                    "AND (p.stato = 'IN_ATTESA' OR p.stato = 'IN_CORSO') " + // Use string values for the enum
                    ") " +
                    ") THEN true ELSE false END",
            nativeQuery = true
    )
    Integer findAvailableSlots(
            @Param("provincia") String provincia,
            @Param("dataEOra") LocalDateTime dataEOra,
            @Param("durata") int durata
    );


    Collection<Prenotazione> findByDataEOraBetweenAndCadenzaNot(LocalDateTime start, LocalDateTime end, Cadenza cadenza);

    Collection<Prenotazione> findByDataEOraBetween(LocalDateTime start, LocalDateTime end);

}
