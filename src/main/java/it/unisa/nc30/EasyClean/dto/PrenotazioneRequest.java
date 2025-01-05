package it.unisa.nc30.EasyClean.dto;


import it.unisa.nc30.EasyClean.model.Cadenza;
import it.unisa.nc30.EasyClean.model.Indirizzo;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrenotazioneRequest {
//TODO da finire con patter e cose da fare dopo aver finito con stripe


    private LocalDateTime dataEOra;

    @Min(value = 1, message = "La durata deve essere almeno di 1 ora")
    private int durata;

    @NotBlank(message = "La cadenza è obbligatoria")//TODO, eventualemnte mettere valore di default
    private Cadenza cadenza;

    @NotNull(message = "Il campo prodotti è obbligatorio")
    private Boolean prodotti;
    //Todo: è opzionale, se non lo inserisce scatta quello di default, quello dell'utente, però tocca chiederglielo poi
    private Indirizzo indirizzo;



}
