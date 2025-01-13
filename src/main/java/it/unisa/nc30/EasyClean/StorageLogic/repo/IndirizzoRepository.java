package it.unisa.nc30.EasyClean.StorageLogic.repo;

import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IndirizzoRepository extends JpaRepository<Indirizzo, Long> {
}
