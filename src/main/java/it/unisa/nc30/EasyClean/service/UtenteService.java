package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Utente;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UtenteService {
    public void createUtente(Utente utente);

    public Utente getUtenteById(int id);

    @Transactional
    public void updateUtente(Utente utente);

    public void deleteUtente(int id);
}
