package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Dipendente;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface DipendenteService {

    public void createDipendente(Dipendente dipendente);

    public Dipendente getDipendenteById(int id);

    public Optional<Dipendente> getDipendenteByEmail(String email);

    @Transactional
    public void updateDipendente(Dipendente dipendente);

    public void deleteDipendente(int id);
}
