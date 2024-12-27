package it.unisa.nc30.EasyClean.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Indirizzo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String via;
    private String citta;

    @Enumerated(EnumType.STRING)
    private Provincia provincia;

}

enum Provincia {
    MILANO,
    TORINO,
    BOLOGNA,
    BOLZANO,
    TRENTO,
    ROMA,
    VENEZIA
}