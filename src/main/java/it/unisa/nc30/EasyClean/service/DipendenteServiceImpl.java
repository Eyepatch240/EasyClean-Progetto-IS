package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Dipendente;
import it.unisa.nc30.EasyClean.repo.DipendenteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DipendenteServiceImpl implements DipendenteService {

    private final DipendenteRepository repo;

    public DipendenteServiceImpl(DipendenteRepository repo) {
        this.repo = repo;
    }

    public void createDipendente(Dipendente dipendente) {
        repo.save(dipendente);
    }

    public Dipendente getDipendenteById(int id) {
        return repo.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    public Optional<Dipendente> getDipendenteByEmail(String email) {
        return repo.findByEmail(email);
    }

    @Transactional
    public void updateDipendente(Dipendente dipendente) {
        if (dipendente == null || dipendente.getId() == 0) {
            throw new IllegalArgumentException("Il dipendente o l'ID del dipendente non può essere null");
        }

        // Aggiornamento con lambda
        repo.findById((int) dipendente.getId()).ifPresentOrElse(existingUser -> {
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
    public void deleteDipendente(int id) {
        repo.deleteById(id);
    }
}
