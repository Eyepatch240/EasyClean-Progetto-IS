package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) utilizzato per trasportare un sottoinsieme di informazioni relative a un utente.
 * Questo DTO è particolarmente utile in contesti in cui non è necessario trasportare tutti i dati dell'utente,
 * ad esempio quando un amministratore desidera visualizzare la lista di utenti iscritti alla piattaforma.
 */
@AllArgsConstructor
@Data
@NoArgsConstructor
public class UtenteSummaryDTO {

    /**
     * Identificativo univoco dell'utente.
     */
    private long id;

    /**
     * Indirizzo email dell'utente.
     */
    private String email;

    /**
     * Nome dell'utente.
     */
    private String nome;

    /**
     * Cognome dell'utente.
     */
    private String cognome;

}
