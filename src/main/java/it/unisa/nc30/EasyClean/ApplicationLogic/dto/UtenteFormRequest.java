package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import it.unisa.nc30.EasyClean.StorageLogic.model.Provincia;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UtenteFormRequest {

    // Il nome deve contenere solo lettere (inclusi caratteri accentati), spazi, apostrofi e trattini
    @Pattern(
            regexp = "^[A-z,À-ù '-]{2,30}$",
            message = "Il nome non può contenere numeri o caratteri speciali"
    )
    private String nome;

    // Il cognome deve contenere solo lettere (inclusi caratteri accentati), spazi, apostrofi e trattini
    @Pattern(
            regexp = "^[A-z,À-ù '-]{2,30}$",
            message = "Il cognome non può contenere numeri o caratteri speciali"
    )
    private String cognome;

    // L'email deve essere in un formato valido
    @Email(message = "Formato email non valido")
    private String email;

    // Il numero di telefono deve essere in formato italiano, con opzione di prefisso internazionale
    @Size(min = 10, message = "Il numero di telefono deve contenere almeno 10 cifre")
    @Pattern(
            regexp = "^(([+])?39)?\\s?((3[0-9][0-9]))(\\d{7})$",
            message = "Il numero di telefono deve essere in formato italiano con opzione di prefisso internazionale"
    )
    private String cellulare;

    // La password deve contenere almeno 6 caratteri e rispettare i requisiti di complessità
    @Size(min = 6, message = "La password deve contenere almeno 6 caratteri")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?_&])[A-Za-z\\d@$!%*?_&]{6,}$",
            message = "La password deve contenere almeno una cifra, una lettera minuscola, una lettera maiuscola e un carattere speciale"
    )
    private String password;

    private String repeatPassword;

    private String oldPassword;

    private Provincia provincia;

    // Il comune deve contenere solo lettere (inclusi caratteri accentati), spazi, apostrofi, trattini e punti
    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ'\\s-,.]+$",
            message = "Il comune non può contenere numeri o caratteri speciali"
    )
    private String citta;

    // La via deve contenere solo lettere (inclusi caratteri accentati), numeri, spazi, apostrofi, trattini, punti e virgole
    @Pattern(
            regexp = "^[a-zA-ZÀ-ÿ0-9,\\s'-.]+$",
            message = "La via non può contenere caratteri speciali (tranne la virgola)"
    )
    private String via;

}