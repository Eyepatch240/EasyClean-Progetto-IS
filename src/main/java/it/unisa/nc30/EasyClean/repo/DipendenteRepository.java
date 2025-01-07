package it.unisa.nc30.EasyClean.repo;

import it.unisa.nc30.EasyClean.model.Dipendente;
import it.unisa.nc30.EasyClean.model.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DipendenteRepository extends JpaRepository<Dipendente, Long> {
    /**
     * Trova un dipendente per email.
     *
     * @param email l'email del dipendente da trovare
     * @return un Optional contenente il dipendente se trovato, altrimenti un Optional vuoto
     */
    Optional<Dipendente> findByEmail(String email);


    @Query(
            "SELECT d " +
                    "FROM Dipendente d " +
                    "WHERE d.indirizzo.provincia = :provincia " +
                    "AND NOT EXISTS ( " +
                    "    SELECT p " +
                    "    FROM Prenotazione p " +
                    "    WHERE p.dipendente = d " +
                    "    AND p.dataEOra = :dataEOra " +
                    "    AND (p.stato = it.unisa.nc30.EasyClean.model.Stato.IN_CORSO " +
                    "         OR p.stato = it.unisa.nc30.EasyClean.model.Stato.IN_ATTESA) " +
                    "    AND p.durata = :durata" +
                    ") "
    )
    List<Dipendente> findDipendentiDisponibili(
            @Param("provincia") String provincia,
            @Param("dataEOra") LocalDateTime dataEOra,
            @Param("durata") int durata
    );
}
