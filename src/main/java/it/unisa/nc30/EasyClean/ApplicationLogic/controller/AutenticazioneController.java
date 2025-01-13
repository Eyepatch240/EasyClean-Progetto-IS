package it.unisa.nc30.EasyClean.ApplicationLogic.controller;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.AutenticazioneService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
public class AutenticazioneController {

    private final AutenticazioneService service;

    /**
     * Gestisce la richiesta di login.
     * Verifica le credenziali fornite e, se valide, allega un token alla risposta come cookie.
     *
     * @param accessoRequest Oggetto contenente le credenziali di accesso.
     * @param response Oggetto HttpServletResponse per gestire la risposta HTTP.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody AccessoRequest accessoRequest,
                                        HttpServletResponse response) {
        try {
            service.login(accessoRequest, response);
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body("Login avvenuto con successo.");
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Si e' verificato un errore durante il login: " + e.getMessage());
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
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        try {
            // Tenta di eseguire il logout
            service.logout(request, response);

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
     * Recupera i dati dell'utente autenticato.
     *
     * @return ResponseEntity con i dati dell'utente o un messaggio di errore.
     */
    @GetMapping("/users/me")
    public ResponseEntity<?> getAuthenticatedUser() {
        try {
            // Recupera i dati dell'utente autenticato
            UtenteProfileDTO utenteProfileDTO = service.getUser();

            // Restituisce i dati con uno status 200 OK
            return ResponseEntity.ok(utenteProfileDTO);
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Aggiorna i dati dell'utente autenticato.
     *
     * @param request Oggetto contenente i nuovi dati dell'utente.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @PutMapping("/users/me")
    public ResponseEntity<String> updateAuthenticatedUser(@Valid @RequestBody UtenteFormRequest request) {
        try {
            // Aggiorna i dati dell'utente autenticato
            service.updateUser(request);

            // Restituisce uno status 204 No Content
            return ResponseEntity
                    .status(HttpStatus.NO_CONTENT)
                    .body("");
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Elimina l'utente autenticato.
     *
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @DeleteMapping("/users/me")
    public ResponseEntity<String> deleteAuthenticatedUser() {
        try {
            // Elimina l'utente autenticato
            service.deleteUser();

            // Restituisce uno status 204 No Content
            return ResponseEntity
                    .status(HttpStatus.NO_CONTENT)
                    .body("");
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/refresh-token")
    public void RefreshAccessToken(HttpServletRequest request, HttpServletResponse response){
        service.refreshAccessToken(request, response);
    }

    /**
     * Recupera i dati di un utente specifico (solo per amministratori).
     *
     * @param id ID dell'utente da recuperare.
     * @return ResponseEntity con i dati dell'utente o un messaggio di errore.
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable long id) {
        try {
            // Recupera i dati dell'utente specificato
            UtenteProfileDTO utenteProfileDTO = service.getUser(id);

            // Restituisce i dati con uno status 200 OK
            return ResponseEntity.ok(utenteProfileDTO);
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Aggiorna i dati di un utente specifico (solo per amministratori).
     *
     * @param request Oggetto contenente i nuovi dati dell'utente.
     * @param id ID dell'utente da aggiornare.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/users/{id}")
    public ResponseEntity<String> updateUser(@Valid @RequestBody UtenteFormRequest request, @PathVariable long id) {
        try {
            // Aggiorna i dati dell'utente specificato
            service.updateUser(request, id);

            // Restituisce uno status 204 No Content con un messaggio di successo
            return ResponseEntity
                    .status(HttpStatus.NO_CONTENT)
                    .body("Dati aggiornati con successo.");
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Elimina un utente specifico (solo per amministratori).
     *
     * @param id ID dell'utente da eliminare.
     * @return ResponseEntity con un messaggio di successo o di errore.
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable long id) {
        try {
            // Elimina l'utente specificato
            service.deleteUser(id);

            // Restituisce uno status 204 No Content con un messaggio di successo
            return ResponseEntity
                    .status(HttpStatus.NO_CONTENT)
                    .body("Eliminazione avvenuta con successo.");
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Recupera un elenco di tutti gli utenti (solo per amministratori).
     *
     * @return ResponseEntity con l'elenco degli utenti o un messaggio di errore.
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/users/all")
    public ResponseEntity<?> getAllUsers() {
        try {
            // Recupera l'elenco dei riepiloghi degli utenti
            List<UtenteSummaryDTO> userSummaries = service.getAllUserSummaries();

            // Restituisce l'elenco con uno status 200 OK
            return ResponseEntity.ok(userSummaries);
        } catch (Exception e) {
            // Gestisce errori imprevisti
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

}
