package it.unisa.nc30.EasyClean.model;

import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDate;
import java.util.Collection;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString

public class Dipendente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String nome;
    @Column(nullable = false)
    private String cognome;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(unique = true)
    private String cellulare;
    @Column(nullable = false)
    private LocalDate dataNascita;
    @Column(unique = true, nullable = false)
    private String codiceFiscale;
    @Column(nullable = false)
    private Boolean patente;

    @OneToOne(cascade = CascadeType.ALL)
    private Indirizzo indirizzo;

    /* TODO:
    @JsonIgnore
    @OneToMany(mappedBy = "dipendente")
    private Collection<Prenotazione> prenotazioni;
    */
}
