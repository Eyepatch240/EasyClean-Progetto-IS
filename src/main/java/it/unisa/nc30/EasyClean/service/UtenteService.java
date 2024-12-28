package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Utente;
import org.springframework.transaction.annotation.Transactional;

public interface UtenteService {
    public void createUtente(Utente utente);

    public Utente getUtenteById(int id);

    @Transactional
    public void updateUtente(Utente utente);

    public void deleteUtente(int id);
}