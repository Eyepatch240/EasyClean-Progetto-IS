package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO utilizzato per rappresentare i dati di accesso (login) inviati dal frontend.
 * I dati vengono inviati in formato JSON e modellati in backend come oggetto AccessoRequest.
 * Questo DTO contiene i campi necessari per l'autenticazione, come email e password.
 */
@Data
public class AccessoRequest {

    /**
     * L'indirizzo email dell'utente. Deve essere obbligatorio e rispettare il formato di un'email valida.
     */
    @NotBlank(message = "L'email è obbligatoria")
    @Email(message = "Formato email non valido")
    private String email;

    /**
     * La password dell'utente. Deve essere obbligatoria.
     */
    @NotBlank(message = "La password è obbligatoria")
    private String password;

}
