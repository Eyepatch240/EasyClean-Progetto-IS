package it.unisa.nc30.EasyClean.repo;


import it.unisa.nc30.EasyClean.model.Prenotazione;
import it.unisa.nc30.EasyClean.model.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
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
            "SELECT CASE WHEN EXISTS ( " +
                    "    SELECT 1 " +
                    "    FROM Dipendente d " +
                    "    WHERE d.indirizzo.provincia = :provincia " +
                    "    AND NOT EXISTS ( " +
                    "        SELECT p " +
                    "        FROM Prenotazione p " +
                    "        WHERE p.dipendente = d " +
                    "        AND p.dataEOra = :dataEOra " +
                    "        AND (p.stato = it.unisa.nc30.EasyClean.model.Stato.IN_CORSO " +
                    "             OR p.stato = it.unisa.nc30.EasyClean.model.Stato.IN_ATTESA) " +
                    "        AND p.durata <= :durata" +
                    "    )" +
                    ") THEN true ELSE false END"
    )
    boolean findHoursSlot(
            @Param("provincia") Provincia provincia,
            @Param("dataEOra") LocalDateTime dataEOra,
            @Param("durata") int durata
    );
}
