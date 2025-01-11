package it.unisa.nc30.EasyClean.service;


import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import it.unisa.nc30.EasyClean.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.model.Pagamento;
import it.unisa.nc30.EasyClean.model.PaymentStatus;
import it.unisa.nc30.EasyClean.model.PaymentType;
import it.unisa.nc30.EasyClean.model.Prenotazione;
import it.unisa.nc30.EasyClean.repo.PagamentoRepository;
import it.unisa.nc30.EasyClean.repo.PrenotazioneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;


@Service
@Transactional
@RequiredArgsConstructor
public class StripePaymentService implements PaymentService {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    private final PagamentoRepository pagamentoRepository;
    private final PrenotazioneRepository prenotazioneRepository;

    @Override
    public PaymentResponse createOneTimePayment(Prenotazione prenotazione) throws PaymentException {
        try {
            Stripe.apiKey = stripeSecretKey;

            Session session = Session.create(createPaymentParams(prenotazione, PaymentType.ONE_TIME));

            // Crea e salva il pagamento
            Pagamento pagamento = Pagamento.builder()
                    .paymentId(session.getId())
                    .paymentType(PaymentType.ONE_TIME)
                    .status(PaymentStatus.CREATED)
                    .amount(toBigDecimalCents(prenotazione.getCosto()))
                    .build();

            pagamentoRepository.save(pagamento);
            pagamento.setPrenotazione(prenotazione);

            return PaymentResponse.builder()
                    .status("success")
                    .paymentId(session.getId())
                    .checkoutUrl(session.getUrl())
                    .build();
        } catch (StripeException e) {
            throw new PaymentException("Errore durante la creazione del pagamento");
        }
    }

    @Override
    public PaymentResponse createSubscription(Prenotazione prenotazione) throws PaymentException {
        try {
            Stripe.apiKey = stripeSecretKey;

            Session session = Session.create(createPaymentParams(prenotazione, PaymentType.SUBSCRIPTION));

            Pagamento pagamento = Pagamento.builder()
                    .paymentId(session.getId())
                    .paymentType(PaymentType.SUBSCRIPTION)
                    .status(PaymentStatus.CREATED)
                    .amount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue())
                    .build();

            pagamentoRepository.save(pagamento);

            return PaymentResponse.builder()
                    .status("success")
                    .paymentId(session.getId())
                    .checkoutUrl(session.getUrl())
                    .build();
        } catch (StripeException e) {
            throw new PaymentException("Errore durante la creazione dell'abbonamento");
        }
    }

    @Override
    public PaymentResponse refundPayment(Pagamento pagamento) throws PaymentException {
        try {
            Stripe.apiKey = stripeSecretKey;

            RefundCreateParams params = RefundCreateParams.builder()
                    .setPaymentIntent(pagamento.getPaymentId())
                    .build();

            Refund refund = Refund.create(params);

            // Aggiorna lo stato del pagamento
            pagamento.setStatus(PaymentStatus.REFUNDED);
            pagamentoRepository.save(pagamento);

            return PaymentResponse.builder()
                    .status("success")
                    .message("Rimborso completato")
                    .paymentId(refund.getId())
                    .build();
        } catch (StripeException e) {
            throw new PaymentException("Errore durante il rimborso");
        }
    }

    @Override
    public Pagamento getPagamento(Long id) throws PaymentException {
        return pagamentoRepository.findById(id)
                .orElseThrow(() -> new PaymentException("Pagamento non trovato"));
    }

    private SessionCreateParams createPaymentParams(Prenotazione prenotazione, PaymentType type) {
        return SessionCreateParams.builder()
                .setMode(type == PaymentType.ONE_TIME ?
                        SessionCreateParams.Mode.PAYMENT :
                        SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl("https://localhost:5173/successPage")
                .setCancelUrl("https://localhost:5173/errorPage")
                .addLineItem(createLineItem(prenotazione))
                .build();
    }

    private SessionCreateParams.LineItem createLineItem(Prenotazione prenotazione) {
        return SessionCreateParams.LineItem.builder()
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency("eur")
                        .setUnitAmount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue())
                        .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                .setName("Servizio Pulizie")
                                .setDescription("Prenotazione #" + prenotazione.getId())
                                .build())
                        .build())
                .setQuantity(1L)
                .build();
    }

    public void delatePaymentAndPrenotation(String paymentId) {
        Optional<Pagamento> pagamento = pagamentoRepository.findByPaymentId(paymentId);
        if (pagamento.isPresent()) {
            Prenotazione prenotazione = pagamento.get().getPrenotazione();
            prenotazioneRepository.delete(prenotazione);
            pagamentoRepository.delete(pagamento.get());
        }
    }

    @Transactional
    public void successfulPayment(String paymentId) {
        Optional<Pagamento> pagamento = pagamentoRepository.findByPaymentId(paymentId);
        pagamento.ifPresent(value -> value.setStatus(PaymentStatus.COMPLETED));
    }

    // TODO: 11/01/2025  implementare lo scheduler per aggiornare lo stato dei pagamenti e delle prenotazioni
    @jakarta.transaction.Transactional
    @Scheduled(zone = "Europe/Rome", cron = "0 0 * * * *")// Ogni ora
    public void paymentstatusScheduler() {//TODO: mettere nomi, confonde con altro scheduler in prenotazioni
        return;
    }


    private Long toBigDecimalCents(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).longValue();

    }

    private BigDecimal fromCents(Long cents) {
        return BigDecimal.valueOf(cents, 2); // Scala automatica di 2
    }
}
