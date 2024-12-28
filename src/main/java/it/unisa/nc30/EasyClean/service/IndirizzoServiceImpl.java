package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Indirizzo;
import it.unisa.nc30.EasyClean.model.Provincia;
import it.unisa.nc30.EasyClean.repo.IndirizzoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Optional;

@Service
public class IndirizzoServiceImpl implements IndirizzoService {

    private final IndirizzoRepository repo;

    public IndirizzoServiceImpl(IndirizzoRepository repo) {
        this.repo = repo;
    }

    public void createIndirizzo(Indirizzo indirizzo) {
        repo.save(indirizzo);
    }

    public Indirizzo getIndirizzoById(int id) {
        return repo.findById(id).orElse(null);
    }

    @Transactional
    public void updateIndirizzo(Indirizzo indirizzo) {
        if (indirizzo == null || indirizzo.getId() == 0) {
            throw new IllegalArgumentException("L'indirizzo o l'ID dell'indirizzo non può essere null");
        }

        // Aggiornamento con lambda
        repo.findById((int) indirizzo.getId()).ifPresentOrElse(existingAddress -> {
            // Validazione e aggiornamento dei campi
            Optional.ofNullable(indirizzo.getCitta())
                    .filter(citta -> !citta.isBlank())
                    .ifPresent(existingAddress::setCitta);

            Optional.ofNullable(indirizzo.getVia())
                    .filter(via -> !via.isBlank())
                    .ifPresent(existingAddress::setVia);


            Optional.ofNullable(indirizzo.getProvincia())
                    .filter(provincia -> EnumSet.allOf(Provincia.class).contains(provincia))
                    .ifPresent(existingAddress::setProvincia);

            // Salvataggio finale
            repo.save(existingAddress);
        }, () -> {
            throw new EntityNotFoundException("Indirizzo con ID " + indirizzo.getId() + " non trovato");
        });
    }


    public void deleteIndirizzo(int id) {
        repo.deleteById(id);
    }
}