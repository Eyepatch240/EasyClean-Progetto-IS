package it.unisa.nc30.EasyClean.ApplicationLogic.controller;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.RegistrazioneService;
import it.unisa.nc30.EasyClean.exception.UserAlreadyRegisteredException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;


@AllArgsConstructor
@RestController
@RequestMapping("/signup")
public class RegistrazioneController {

    private final RegistrazioneService service;

    /**
     * Gestisce la richiesta di registrazione di un nuovo utente.
     *
     * @param request Oggetto contenente i dati della richiesta di registrazione.
     * @return ResponseEntity con messaggio e status sulla base dell'esito della richiesta.
     */
    @PostMapping
    public ResponseEntity<String> registrazione(@Valid @RequestBody UtenteFormRequest request) {
        try {
            service.registrazioneUtente(request);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("Utente registrato con successo");
        } catch (UserAlreadyRegisteredException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Utente già registrato: " + e.getMessage());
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errorMessage = Objects.requireNonNull(ex.getBindingResult().getFieldError()).getDefaultMessage();
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Dati della richiesta non validi: " + errorMessage);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Dati della richiesta non validi: " + ex.getMessage());
    }
}