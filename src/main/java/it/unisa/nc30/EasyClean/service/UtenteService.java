package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.repo.UtenteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
public class UtenteService {

    private final UtenteRepository repo;

    public UtenteService(UtenteRepository repo) {
        this.repo = repo;
    }

    public void createUtente(Utente utente) {
        repo.save(utente);
    }

    public Utente getUtente(int id) {
        return repo.findById(id).orElse(null);
    }

}
