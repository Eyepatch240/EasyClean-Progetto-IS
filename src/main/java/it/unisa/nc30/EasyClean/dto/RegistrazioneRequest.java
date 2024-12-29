package it.unisa.nc30.EasyClean.dto;

import it.unisa.nc30.EasyClean.model.Provincia;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistrazioneRequest {

    // Il nome è obbligatorio e non può contenere numeri o caratteri speciali
    @NotBlank(message = "Il nome è obbligatorio")
    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ\\s]+$", // Consente lettere (inclusi caratteri accentati) e spazi
            message = "Il nome non può contenere numeri o caratteri speciali"
    )
    private String nome;

    // Il cognome è obbligatorio e non può contenere numeri o caratteri speciali
    @NotBlank(message = "Il cognome è obbligatorio")
    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ\\s]+$", // Consente lettere (inclusi caratteri accentati) e spazi
            message = "Il cognome non può contenere numeri o caratteri speciali"
    )
    private String cognome;

    // L'email è obbligatoria e deve essere in un formato valido
    @NotBlank(message = "L'email è obbligatoria")
    @Email(message = "Formato email non valido")
    private String email;

    // La password è obbligatoria, deve contenere almeno 6 caratteri e rispettare i requisiti di complessità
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

    @NotBlank(message = "Selezionare la provincia è obbligatorio")
    private Provincia provincia;

    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ\\s]+$", // Consente lettere (inclusi caratteri accentati) e spazi
            message = "la citta' non può contenere numeri o caratteri speciali"
    )
    private String citta;

    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ\\s]+$", // Consente lettere (inclusi caratteri accentati) e spazi
            message = "la citta' non può contenere numeri o caratteri speciali"
    )
    private String via;
}