package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Utente;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UtenteService {

    void createUtente(Utente utente);

    Utente getUtenteById(long id);

    Optional<Utente> getUtenteByEmail(String email);

    @Transactional
    void updateUtente(Utente utente);

    void deleteUtente(long id);
}