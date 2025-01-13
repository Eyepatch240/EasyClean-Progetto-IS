package it.unisa.nc30.EasyClean.StorageLogic.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Builder // Add the @Builder annotation
public class Pagamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String paymentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentType paymentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private Long amount;

    @OneToMany(mappedBy = "pagamento")
    @OrderBy("dataEOra DESC")
    @JsonIgnore
    @Builder.Default // Ensure the default value is used when using the builder
    private Collection<Prenotazione> prenotazioni = new ArrayList<>(); // Initialize here


}


