package it.unisa.nc30.EasyClean.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString

public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    @Min(1) @Max(5)
    private int numStelle;
    @Column(nullable = false)
    String descrizione;

    @OneToOne(cascade = CascadeType.ALL)
    private Prenotazione prenotazione;
}
