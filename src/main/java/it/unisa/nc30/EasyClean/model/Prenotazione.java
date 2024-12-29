package it.unisa.nc30.EasyClean.model;


import jakarta.persistence.*;
import lombok.Data;
import net.minidev.json.annotate.JsonIgnore;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;

@Data
@Entity
public class Prenotazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalDateTime dataEOra;
    private int durata;
    private Cadenza cadenza;
    private Boolean prodotti;
    private BigDecimal costo;

    @OneToOne(cascade = CascadeType.ALL)
    private Indirizzo indirizzo;


    @JsonIgnore
    @ManyToMany
    private Collection<Utente> utenti;

}