package it.unisa.nc30.EasyClean.StorageLogic.repo;


import it.unisa.nc30.EasyClean.StorageLogic.model.Cadenza;
import it.unisa.nc30.EasyClean.StorageLogic.model.Prenotazione;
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


    /**
     * Trova tutte le prenotazioni che si trovano tra due date specificate e che non hanno una cadenza specificata.
     *
     * @param start   La data e ora di inizio del periodo di ricerca.
     * @param end     La data e ora di fine del periodo di ricerca.
     * @param cadenza La cadenza da escludere dalla ricerca.
     * @return Una collezione di prenotazioni che soddisfano i criteri di ricerca.
     */
    Collection<Prenotazione> findByDataEOraBetweenAndCadenzaNot(LocalDateTime start, LocalDateTime end, Cadenza cadenza);

    /**
     * Trova tutte le prenotazioni che si trovano tra due date specificate o che hanno una durata che si sovrappone
     * al periodo specificato, escludendo quelle con stato 'CONCLUSA' o 'ANNULLATA'.
     *
     * @param start La data e ora di inizio del periodo di ricerca.
     * @param end   La data e ora di fine del periodo di ricerca.
     * @return Una collezione di prenotazioni che soddisfano i criteri di ricerca.
     */
    @Query(value = "SELECT p.* " +
            "FROM Prenotazione p " +
            "WHERE (p.dataEOra BETWEEN :start AND :end) " +
            "OR (DATE_ADD(p.dataEOra, INTERVAL p.durata HOUR) BETWEEN :start AND :end) " +
            "AND p.stato NOT IN ('CONCLUSA', 'ANNULLATA')", nativeQuery = true)
    Collection<Prenotazione> findByDataEOraPlusDurataBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

}
