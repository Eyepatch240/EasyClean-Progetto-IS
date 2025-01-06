package it.unisa.nc30.EasyClean.model;


import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ToString(exclude = "utente")
@Data
@Entity
public class Prenotazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private LocalDateTime dataEOra;//data e ora scelta per la prenotazione
    private int durata; // Todo: eventualemnte LocalTime
    private Cadenza cadenza;
    private Stato stato = Stato.IN_ATTESA;
    private Boolean prodotti;
    private BigDecimal costo;

    @ManyToOne
    private Utente utente;

    //Todo: da modificare la documentazione
    @ManyToOne(cascade = CascadeType.ALL)
    private Indirizzo indirizzo;

    @ManyToOne
    private Dipendente dipendente;


}