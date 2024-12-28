package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Indirizzo;
import it.unisa.nc30.EasyClean.repo.IndirizzoRepository;
import org.springframework.stereotype.Service;

@Service
public class IndirizzoService {

    private final IndirizzoRepository repo;

    public IndirizzoService(IndirizzoRepository repo) {
        this.repo = repo;
    }

    public void createIndirizzo(Indirizzo indirizzo) {
        repo.save(indirizzo);
    }

    public Indirizzo getIndirizzoById(int id) {
        return repo.findById(id).orElse(null);
    }

    public Indirizzo getIndirizzoByUser(int id) {
        return repo.findById(id).orElse(null);
    }

    public void deleteIndirizzo(int id) {
        repo.deleteById(id);
    }
}
