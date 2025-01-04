package it.unisa.nc30.EasyClean.repo;

import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtenteRepository extends JpaRepository<Utente, Long> {

    Optional<Utente> findByEmail(String email);

    Optional<Utente> findById(long id);

    @Query("SELECT new it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO(u.id, u.email, u.nome, u.cognome) FROM Utente u")
    List<UtenteSummaryDTO> findAllUtenteSummaries();
}
