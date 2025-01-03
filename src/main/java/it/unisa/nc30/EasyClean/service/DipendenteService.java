package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Dipendente;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface DipendenteService {

    void createDipendente(Dipendente dipendente);

    Dipendente getDipendenteById(long id);

    Optional<Dipendente> getDipendenteByEmail(String email);

    @Transactional
    void updateDipendente(Dipendente dipendente);

    void deleteDipendente(long id);
}
