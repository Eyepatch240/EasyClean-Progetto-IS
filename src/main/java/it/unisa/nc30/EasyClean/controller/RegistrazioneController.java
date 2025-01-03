package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.RegistrazioneRequest;
import it.unisa.nc30.EasyClean.service.RegistrazioneServiceImpl;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller per la gestione delle richieste di registrazione degli utenti.
 * Espone un endpoint per la registrazione di un nuovo utente.
 */
@AllArgsConstructor
@RestController
@RequestMapping("/signup")
public class RegistrazioneController {

    private final RegistrazioneServiceImpl service;

    /**
     * Gestisce la richiesta di registrazione di un nuovo utente.
     *
     * @param request Oggetto contenente i dati della richiesta di registrazione.
     * @return ResponseEntity con messaggio e status sulla base dell'esito della richiesta.
     */
    @PostMapping
    public ResponseEntity<String> registrazione(@Valid @RequestBody RegistrazioneRequest request) {
        try {
        // Chiama il servizio per registrare l'utente
        service.registrazioneUtente(request);

        // Restituisce una risposta con stato HTTP 201 e un messaggio di successo
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Utente registrato con successo");
        } catch (IllegalArgumentException e) {
            // Gestisce il caso in cui i dati della richiesta non sono validi
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Dati della richiesta non validi: " + e.getMessage());
        } catch (Exception e) {
            // Gestisce altri errori imprevisti
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Si è verificato un errore durante la registrazione: " + e.getMessage());
    }
    }

}
