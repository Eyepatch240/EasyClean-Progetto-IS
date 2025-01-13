package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import it.unisa.nc30.EasyClean.StorageLogic.model.Cadenza;
import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Stato;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Classe di richiesta per la creazione o l'aggiornamento di una prenotazione.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrenotazioneRequest {
    // TODO: da finire con pattern e cose da fare dopo aver finito con Stripe


    /**
     * Identificativo della prenotazione.
     */

    private long    id;

    /**
     * Data e ora della prenotazione.
     */
    private LocalDateTime dataEOra;

    /**
     * Durata della prenotazione in ore.
     * Deve essere almeno di 1 ora.
     */
    @Min(value = 1, message = "La durata deve essere almeno di 1 ora.")
    @Max(value = 4, message = "La durata deve essere di massimo 4 ore.")
    private int durata;

    /**
     * Cadenza della prenotazione.
     * Campo obbligatorio.
     */
    @NotBlank(message = "La cadenza è obbligatoria") // TODO: eventualmente mettere valore di default
    private Cadenza cadenza;

    /**
     * Indica se la prenotazione include prodotti.
     * Campo obbligatorio.
     */
    @NotNull(message = "Il campo prodotti è obbligatorio")
    private Boolean prodotti;

    /**
     * Indica lo stato della prenotazione.
     * Campo obbligatorio.
     */
    private Stato stato;

    /**
     * Indirizzo della prenotazione.
     * Campo opzionale, se non inserito viene utilizzato l'indirizzo di default dell'utente.
     */
    // TODO: è opzionale, se non lo inserisce scatta quello di default, quello dell'utente, però tocca chiederglielo poi
    private Indirizzo indirizzo;

}
