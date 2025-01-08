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
            value = "SELECT d.* " +
                    "FROM Dipendente d " +
                    "JOIN Indirizzo i ON d.indirizzo_id = i.id " +
                    "WHERE i.provincia = :provincia " +
                    "AND NOT EXISTS ( " +
                    "    SELECT 1 " +
                    "    FROM Prenotazione p " +
                    "    WHERE p.dipendente_id = d.id " +
                    "    AND ( " +
                    "        (p.dataEOra < DATE_ADD(:dataEOra, INTERVAL :durata HOUR)) " +
                    "        AND (DATE_ADD(p.dataEOra, INTERVAL p.durata HOUR) > :dataEOra) " +
                    "    ) " +
                    "    AND (p.stato = 'IN_ATTESA' OR p.stato = 'IN_CORSO') " +
                    ")",
            nativeQuery = true
    )
    List<Dipendente> findAvailableDipendenti(
            @Param("provincia") String provincia,
            @Param("dataEOra") LocalDateTime dataEOra,
            @Param("durata") int durata
    );
}
