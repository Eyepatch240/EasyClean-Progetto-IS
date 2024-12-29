package it.unisa.nc30.EasyClean.model;

import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;
import org.hibernate.annotations.ColumnDefault;

import java.util.Collection;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString

public class Utente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String nome;
    @Column(nullable = false)
    private String cognome;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(unique = true)
    private String cellulare;
    @ColumnDefault("false")
    private boolean admin = false;

    @OneToOne(cascade = CascadeType.ALL)
    private Indirizzo indirizzo;

    /* TODO:
    @JsonIgnore
    @OneToMany(mappedBy = "utenti")
    private Collection<Prenotazione> prenotazioni;
    */
}
