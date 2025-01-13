package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Provincia;
import it.unisa.nc30.EasyClean.StorageLogic.repo.IndirizzoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Optional;

@AllArgsConstructor
@Service
public class IndirizzoServiceImpl implements IndirizzoService {

    private final IndirizzoRepository repo;

    public void createIndirizzo(Indirizzo indirizzo) {
        if (indirizzo == null) {
            throw new IllegalArgumentException("L'indirizzo non può essere null");
        }
        repo.save(indirizzo);
    }

    public Indirizzo getIndirizzoById(long id) {
        return repo.findById(id).orElse(null);
    }

    @Transactional
    public void updateIndirizzo(Indirizzo indirizzo) {
        if (indirizzo == null || indirizzo.getId() <= 0) {
            throw new IllegalArgumentException("L'indirizzo o l'ID dell'indirizzo non può essere null o minore o uguale a zero");
        }

        // Aggiornamento con lambda
        repo.findById(indirizzo.getId()).ifPresentOrElse(existingAddress -> {
            // Validazione e aggiornamento dei campi
            Optional.ofNullable(indirizzo.getProvincia())
                    .filter(provincia -> EnumSet.allOf(Provincia.class).contains(provincia))
                    .ifPresent(existingAddress::setProvincia);

            Optional.ofNullable(indirizzo.getCitta())
                    .filter(citta -> !citta.isBlank())
                    .ifPresent(existingAddress::setCitta);

            Optional.ofNullable(indirizzo.getVia())
                    .filter(via -> !via.isBlank())
                    .ifPresent(existingAddress::setVia);

            // Salvataggio finale
            repo.save(existingAddress);
        }, () -> {
            throw new EntityNotFoundException("Indirizzo con ID " + indirizzo.getId() + " non trovato");
        });
    }


    public void deleteIndirizzo(long id) {
        repo.deleteById(id);
    }
}