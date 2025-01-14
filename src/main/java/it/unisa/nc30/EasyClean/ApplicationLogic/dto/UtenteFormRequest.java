package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import it.unisa.nc30.EasyClean.StorageLogic.model.Provincia;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Classe DTO (Data Transfer Object) per la gestione delle richieste di modifica o creazione di un utente.
 * Contiene i campi necessari per la registrazione o l'aggiornamento di un utente, con relative validazioni.
 */
@Data
public class UtenteFormRequest {

    /**
     * Nome dell'utente.
     * Deve contenere solo lettere (inclusi caratteri accentati), spazi, apostrofi e trattini.
     * Lunghezza minima: 2 caratteri, massima: 30 caratteri.
     */
    @Pattern(
            regexp = "^[A-z,À-ù '-]{2,30}$",
            message = "Il nome non può contenere numeri o caratteri speciali"
    )
    private String nome;

    /**
     * Cognome dell'utente.
     * Deve contenere solo lettere (inclusi caratteri accentati), spazi, apostrofi e trattini.
     * Lunghezza minima: 2 caratteri, massima: 30 caratteri.
     */
    @Pattern(
            regexp = "^[A-z,À-ù '-]{2,30}$",
            message = "Il cognome non può contenere numeri o caratteri speciali"
    )
    private String cognome;

    /**
     * Email dell'utente.
     * Deve essere in un formato valido.
     */
    @Email(message = "Formato email non valido")
    private String email;

    /**
     * Numero di telefono dell'utente.
     * Deve essere in formato italiano, con opzione di prefisso internazionale.
     * Lunghezza minima: 10 cifre.
     */
    @Size(min = 10, message = "Il numero di telefono deve contenere almeno 10 cifre")
    @Pattern(
            regexp = "^(([+])?39)?\\s?((3[0-9][0-9]))(\\d{7})$",
            message = "Il numero di telefono deve essere in formato italiano con opzione di prefisso internazionale"
    )
    private String cellulare;

    /**
     * Password dell'utente.
     * Deve contenere almeno 6 caratteri e rispettare i requisiti di complessità:
     * - Almeno una lettera maiuscola
     * - Almeno una cifra
     * - Almeno un carattere speciale (@$!%*?_&)
     */
    @Size(min = 6, message = "La password deve contenere almeno 6 caratteri")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?_&])[A-Za-z\\d@$!%*?_&]{6,}$",
            message = "La password deve contenere almeno una cifra, una lettera minuscola, una lettera maiuscola e un carattere speciale"
    )
    private String password;

    /**
     * Campo per la ripetizione della password.
     * Utilizzato per confermare la password inserita.
     */
    private String repeatPassword;

    /**
     * Vecchia password dell'utente.
     * Utilizzata per l'aggiornamento della password.
     */
    private String oldPassword;

    /**
     * Provincia di residenza dell'utente.
     * Rappresentata come un oggetto di tipo Provincia.
     */
    @NotNull(message = "Il provincia non può essere nulla")
    private Provincia provincia;

    /**
     * Comune di residenza dell'utente.
     * Deve contenere solo lettere (inclusi caratteri accentati), spazi, apostrofi, trattini e punti.
     */
    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ'\\s-,.]+$",
            message = "Il comune non può contenere numeri o caratteri speciali"
    )
    private String citta;

    /**
     * Via di residenza dell'utente.
     * Deve contenere solo lettere (inclusi caratteri accentati), numeri, spazi, apostrofi, trattini, punti e virgole.
     */
    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ0-9,\\s'-.]+$",
            message = "La via non può contenere caratteri speciali (tranne la virgola)"
    )
    private String via;

}