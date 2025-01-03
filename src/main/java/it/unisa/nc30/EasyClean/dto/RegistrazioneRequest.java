package it.unisa.nc30.EasyClean.dto;

import it.unisa.nc30.EasyClean.model.Provincia;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegistrazioneRequest {

    // Il nome è obbligatorio e non può contenere numeri o caratteri speciali
    @NotBlank(message = "Il nome è obbligatorio")
    @Pattern(
        regexp = "^[a-zA-ZÀ-ÿ\\s]{2,30}$", // Consente lettere (inclusi caratteri accentati) e spazi, con lunghezza tra 2 e 30
        message = "Il nome non può contenere numeri o caratteri speciali e deve essere compreso tra 2 e 30 caratteri"
    )
    private String nome;

    // Il cognome è obbligatorio e non può contenere numeri o caratteri speciali
    @NotBlank(message = "Il cognome è obbligatorio")
    @Pattern(
        regexp = "^[a-zA-ZÀ-ÿ\\s]{2,30}$", // Consente lettere (inclusi caratteri accentati) e spazi, con lunghezza tra 2 e 30
        message = "Il cognome non può contenere numeri o caratteri speciali e deve essere compreso tra 2 e 30 caratteri"
    )
    private String cognome;

    // L'email è obbligatoria e deve essere in un formato valido
    @NotBlank(message = "L'email è obbligatoria")
    @Email(message = "Formato email non valido")
    private String email;

    // La password è obbligatoria, deve contenere almeno 6 caratteri e rispettare i
    // requisiti di complessità
    @NotBlank(message = "La password è obbligatoria")
    @Size(min = 6, message = "La password deve contenere almeno 6 caratteri")
    @Pattern(
            regexp = "^((?=\\S*?[A-Z])(?=\\S*?[a-z])(?=\\S*?[0-9]).{6,})\\S$",
            message = "La password deve contenere almeno una cifra, una lettera minuscola," +
                    " una lettera maiuscola e un carattere speciale"
    )
    private String password;

    // La ripetizione della password è obbligatoria
    @NotBlank(message = "Ripetere la password è obbligatorio")
    private String repeatPassword;

    @NotNull(message = "Selezionare la provincia è obbligatorio")
    private Provincia provincia;

    @Pattern(
        regexp = "^[a-zA-ZÀ-ÿ'\\s\\-,.]+$", // Permette lettere, apostrofi, spazi, trattini, punti e virgole
        message = "Il nome della città non può contenere caratteri speciali non validi"
    )
    private String citta;

    @Pattern(
        regexp = "^[a-zA-ZÀ-ÿ0-9,\\s'\\-.]+$", // Permette lettere, numeri, virgole, spazi, apostrofi, trattini e punti
        message = "La via non può contenere caratteri speciali non validi (tranne virgola, apostrofo, trattino e punto)"
    )
    private String via;

}