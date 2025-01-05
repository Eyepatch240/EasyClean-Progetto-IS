package it.unisa.nc30.EasyClean.repo;


import it.unisa.nc30.EasyClean.model.Prenotazione;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}
