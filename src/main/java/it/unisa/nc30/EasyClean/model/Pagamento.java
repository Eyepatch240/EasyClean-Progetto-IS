package it.unisa.nc30.EasyClean.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.UniqueElements;
import org.springframework.data.annotation.Id;

@AllArgsConstructor
@Builder
@NoArgsConstructor
@Data
@Entity
public class Pagamento {
//TODO: aggiungere relazione con prenotazione
    @jakarta.persistence.Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String sessionId;

    @Column(nullable = false)
    private PaymentType paymentType;

    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private Long amount;

}


