package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Classe DTO (Data Transfer Object) che rappresenta il profilo di un utente.
 * Contiene le informazioni principali di un utente, inclusi i dettagli di contatto e l'indirizzo.
 */
@AllArgsConstructor
@Data
@NoArgsConstructor
public class UtenteProfileDTO {

    /**
     * Indica se l'utente ha privilegi di amministratore.
     */
    private boolean isAdmin;

    /**
     * L'indirizzo email dell'utente.
     */
    private String email;

    /**
     * Il nome dell'utente.
     */
    private String nome;

    /**
     * Il cognome dell'utente.
     */
    private String cognome;

    /**
     * L'indirizzo dell'utente, rappresentato come un oggetto di tipo {@link Indirizzo}.
     */
    private Indirizzo indirizzo;

    /**
     * Il numero di cellulare dell'utente.
     */
    private String cellulare;

}
