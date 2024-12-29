package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.repo.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UtenteServiceImpl implements UtenteService {

    private final UtenteRepository repo;
    private final PasswordEncoder passwordEncoder;

    public UtenteServiceImpl(UtenteRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    public void createUtente(Utente utente) {
        repo.save(utente);
    }

    public Utente getUtenteById(int id) {
        return repo.findById(id).orElse(null);
    }

    public Optional<Utente> getUtenteByEmail(String email) {
        return repo.findByEmail(email);
    }

    @Transactional
    public void updateUtente(Utente utente) {
        if (utente == null || utente.getId() == 0) {
            throw new IllegalArgumentException("L'utente o l'ID dell'utente non può essere null");
        }

        // Aggiornamento con lambda
        repo.findById((int) utente.getId()).ifPresentOrElse(existingUser -> {
            // Validazione e aggiornamento dei campi
            Optional.ofNullable(utente.getNome())
                    .filter(nome -> !nome.isBlank())
                    .ifPresent(existingUser::setNome);

            Optional.ofNullable(utente.getCognome())
                    .filter(cognome -> !cognome.isBlank())
                    .ifPresent(existingUser::setCognome);

            Optional.ofNullable(utente.getEmail())
                    .filter(email -> !email.isBlank())
                    .ifPresent(existingUser::setEmail);
            //TODO: da finire password, inserire crittografia e varie validazioni
            Optional.ofNullable(utente.getPassword())
                    .filter(password -> !password.isBlank())
                    .ifPresent(password -> existingUser.setPassword(passwordEncoder.encode(password)));

            // Salvataggio finale
            repo.save(existingUser);
        }, () -> {
            throw new EntityNotFoundException("Utente con ID " + utente.getId() + " non trovato");
        });
    }

    public void deleteUtente(int id) {
        repo.deleteById(id);
    }

}