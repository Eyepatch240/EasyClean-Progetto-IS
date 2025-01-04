package it.unisa.nc30.EasyClean.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.validator.constraints.Range;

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
    @Min(1)
    @Max(5)
    //@Range(min = 1, max = 5)
    private int numStelle;
    @Column(nullable = false)//TODO: potrebbe anche non commentare, no???
    private String descrizione;

    @OneToOne
    private Prenotazione prenotazione;
}
