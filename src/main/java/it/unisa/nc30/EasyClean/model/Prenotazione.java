package it.unisa.nc30.EasyClean.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ToString(exclude = "utente")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Prenotazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private LocalDateTime dataEOra;//data e ora scelta per la prenotazione
    private int durata; // Todo: eventualmente LocalTime
    @Enumerated(EnumType.STRING)
    private Cadenza cadenza;
    @Enumerated(EnumType.STRING)
    private Stato stato = Stato.IN_ATTESA;
    private Boolean prodotti;
    private BigDecimal costo;

    @JsonIgnore
    @ManyToOne
    @JsonIgnore
    private Utente utente;

    @OneToOne(cascade = CascadeType.ALL)
    private Indirizzo indirizzo;

    @ManyToOne
    private Dipendente dipendente;


}