package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.service.AutenticazioneServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@AllArgsConstructor
@RestController
public class AutenticazioneController {

    private final AutenticazioneServiceImpl service;

    /**
     * Gestisce la richiesta di login.
     * Verifica le credenziali fornite e, se valide, allega un token alla risposta, salvato come cookie.
     *
     * @param accessoRequest Oggetto contenente le credenziali di accesso.
     * @param response Oggetto HttpServletResponse per gestire la risposta HTTP.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody AccessoRequest accessoRequest,
                                        HttpServletResponse response) {
        if (service.verify(accessoRequest)) {
            // Allega il token alla risposta come cookie
            service.attachToken(accessoRequest, response);

            // Restituisce uno status 200 OK con un messaggio di successo
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body("Login avvenuto con successo");
        } else {
            // Restituisce uno status 401 Unauthorized con un messaggio di errore
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Credenziali non valide");
        }
    }

    /**
     * Gestisce la richiesta di logout.
     * Rimuove il token di autenticazione dalla risposta.
     *
     * @param response Oggetto HttpServletResponse per gestire la risposta HTTP.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @GetMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response) {
        try {
            // Tenta di eseguire il logout
        service.logout(response);

            // Restituisce una risposta 200 OK con un messaggio di successo
        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Logout avvenuto con successo");
        } catch (Exception e) {
            // Gestisce errori imprevisti durante il logout
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Si è verificato un errore durante il logout: " + e.getMessage());
    }
    }

    /**
     * Recupera i dati di un utente specifico tramite il suo ID.
     *
     * @param id ID dell'utente da recuperare.
     * @return ResponseEntity con i dati dell'utente o un messaggio di errore.
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable long id) {
        try {
            // Recupera i dati dell'utente
            Utente utente = service.getUserData(id);

            // Restituisce i dati dell'utente come JSON con uno status 200 OK
            return ResponseEntity.ok(utente);
        } catch (AccessDeniedException e) {
            // Gestisce l'accesso non autorizzato
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            // Gestisce altre eccezioni (ad esempio, utente non trovato, errore interno del server)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Aggiorna i dati di un utente specifico tramite il suo ID.
     *
     * @param utente Oggetto Utente contenente i nuovi dati.
     * @param id ID dell'utente da aggiornare.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<String> updateUser(@RequestBody Utente utente, @PathVariable long id) {
        try {
            // Tenta di aggiornare i dati dell'utente
            service.updateUserData(utente, id);

            // Restituisce una risposta 200 OK con un messaggio di successo
            return ResponseEntity.ok("Utente con l'id " + id + " aggiornato con successo.");
        } catch (AccessDeniedException e) {
            // Gestisce l'accesso non autorizzato
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (EntityNotFoundException e) {
            // Gestisce il caso in cui l'utente non viene trovato
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            // Gestisce input non validi (ad esempio, utente nullo o ID non valido)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            // Gestisce altri errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Si e' verificato un errore provando ad aggiornare l'utente: " + e.getMessage());
        }
    }

    /**
     * Elimina un utente specifico tramite il suo ID.
     *
     * @param id ID dell'utente da eliminare.
     * @param response Oggetto HttpServletResponse per gestire la risposta HTTP.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable long id, HttpServletResponse response) {
        try {
            // Tenta di eliminare i dati dell'utente
            service.deleteUserData(id);

            // Restituisce una risposta 200 OK con un messaggio di successo
            return ResponseEntity.ok("Utente con l'id  " + id + " eliminato con successo");
        } catch (AccessDeniedException e) {
            // Gestisce l'accesso non autorizzato
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (EntityNotFoundException e) {
            // Gestisce il caso in cui l'utente non viene trovato
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            // Gestisce altri errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Si e' verificato un errore provando ad eliminare l'utente: " + e.getMessage());
        }
    }

    /**
     * Recupera un elenco di tutti gli utenti (solo per amministratori).
     *
     * @return ResponseEntity con l'elenco degli utenti, o un messaggio di errore.
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/users/all")
    public ResponseEntity<List<UtenteSummaryDTO>> getAllUsers() {
        try {
            // Recupera l'elenco dei riepiloghi degli utenti dal servizio
            List<UtenteSummaryDTO> userSummaries = service.getAllUsers();

            // Restituisce l'elenco con uno status 200 OK
            return ResponseEntity.ok(userSummaries);
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
