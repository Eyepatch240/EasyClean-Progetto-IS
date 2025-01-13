package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.StorageLogic.model.Dipendente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.DipendenteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class DipendenteServiceImpl implements DipendenteService {

    private final DipendenteRepository repo;

    @Override
    public void createDipendente(Dipendente dipendente) {
        repo.save(dipendente);
    }

    @Override
    public Dipendente getDipendenteById(long id) {
        return repo.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    @Override
    public Optional<Dipendente> getDipendenteByEmail(String email) {
        return repo.findByEmail(email);
    }

    @Override
    public List<Dipendente> getAvailableDipendenti(String provincia, LocalDateTime dataEOra, int durata) {
        return repo.findAvailableDipendenti(provincia, dataEOra, durata);
    }

    @Override
    @Transactional
    public void updateDipendente(Dipendente dipendente) {
        if (dipendente == null || dipendente.getId() == 0) {
            throw new IllegalArgumentException("Il dipendente o l'ID del dipendente non può essere null");
        }

        // Aggiornamento con lambda
        repo.findById(dipendente.getId()).ifPresentOrElse(existingUser -> {
            // Validazione e aggiornamento dei campi
            Optional.ofNullable(dipendente.getNome())
                    .filter(nome -> !nome.isBlank())
                    .ifPresent(existingUser::setNome);

            Optional.ofNullable(dipendente.getCognome())
                    .filter(cognome -> !cognome.isBlank())
                    .ifPresent(existingUser::setCognome);

            Optional.ofNullable(dipendente.getEmail())
                    .filter(email -> !email.isBlank())
                    .ifPresent(existingUser::setEmail);

            // Salvataggio finale
            repo.save(existingUser);
        }, () -> {
            throw new EntityNotFoundException("Utente con ID " + dipendente.getId() + " non trovato");
        });
    }

    @Override
    public void deleteDipendente(long id) {
        repo.deleteById(id);
    }
}
