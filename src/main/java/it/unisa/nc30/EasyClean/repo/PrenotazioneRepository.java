package it.unisa.nc30.EasyClean.repo;

import it.unisa.nc30.EasyClean.model.Indirizzo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrenotazioneRepository extends JpaRepository<Indirizzo, Integer> {
}
