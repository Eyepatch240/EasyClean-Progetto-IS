package it.unisa.nc30.EasyClean.repo;

import it.unisa.nc30.EasyClean.model.Dipendente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
