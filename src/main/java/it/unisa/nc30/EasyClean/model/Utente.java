package it.unisa.nc30.EasyClean.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Utente {

    @Id
    @GeneratedValue
    private int id;
    private String nome;
    private String cognome;
    private String email;
    private String password;

}
