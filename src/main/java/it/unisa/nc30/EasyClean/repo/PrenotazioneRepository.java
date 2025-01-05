package it.unisa.nc30.EasyClean.repo;


import it.unisa.nc30.EasyClean.model.Prenotazione;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PrenotazioneRepository extends JpaRepository<Prenotazione, Long> {
    @Query("SELECT p FROM Prenotazione p WHERE p.utente.id = ?1 ORDER BY p.dataEOra DESC")
    List<Prenotazione> findAllByUtenteId(long id);

}
