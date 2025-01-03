package it.unisa.nc30.EasyClean.model;


import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
public class Prenotazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private LocalDateTime dataEOra;//data e ora scelta per la prenotazione
    private int durata;
    private Cadenza cadenza;
    private Stato stato;
    private Boolean prodotti;
    private BigDecimal costo;


    @ManyToOne
    private Utente utente;

    @OneToOne
    private Indirizzo indirizzo;


    @ManyToOne
    private Dipendente dipendente;

}