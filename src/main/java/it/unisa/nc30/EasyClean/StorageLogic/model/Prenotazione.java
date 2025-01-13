package it.unisa.nc30.EasyClean.StorageLogic.model;



import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ToString(exclude = {"utente", "dipendente", "pagamento"})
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
    @Builder.Default
    @Enumerated(EnumType.STRING)
    private Stato stato = Stato.IN_ATTESA;
    private Boolean prodotti;
    private BigDecimal costo;


    @ManyToOne
    private Utente utente;

    @OneToOne(cascade = CascadeType.ALL)
    private Indirizzo indirizzo;

    @ManyToOne
    private Dipendente dipendente;

    @ManyToOne
    private Pagamento pagamento;
}