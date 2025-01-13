package it.unisa.nc30.EasyClean.StorageLogic.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.util.Collection;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = "prenotazioni")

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
    private String cellulare;
    @ColumnDefault("false")
    @Builder.Default
    private boolean admin = false;

    @OneToOne(cascade = CascadeType.ALL)
    private Indirizzo indirizzo;

    @JsonIgnore
    @OneToMany(mappedBy = "utente", cascade = CascadeType.ALL)
    @OrderBy("dataEOra")
    private Collection<Prenotazione> prenotazioni;

}
