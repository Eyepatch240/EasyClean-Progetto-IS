package it.unisa.nc30.EasyClean.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import it.unisa.nc30.EasyClean.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.model.*;
import it.unisa.nc30.EasyClean.repo.PagamentoRepository;
import it.unisa.nc30.EasyClean.repo.PrenotazioneRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class StripePaymentAdapter implements PaymentAdapter {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    private final PagamentoRepository pagamentoRepository;
    private final PrenotazioneRepository prenotazioneRepository;
    private static final Logger logger = LoggerFactory.getLogger(StripePaymentAdapter.class);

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
            logger.debug("Creating subscription for Prenotazione: {}", prenotazione.getId());

            // Verify Stripe API Key
            if (stripeSecretKey == null || stripeSecretKey.isEmpty()) {
                throw new PaymentException("Stripe API key is not configured");
            }
            Stripe.apiKey = stripeSecretKey;
            logger.debug("Using Stripe API Key: {}", stripeSecretKey);

            // Generate payment parameters
            SessionCreateParams params = createPaymentParams(prenotazione, PaymentType.SUBSCRIPTION);
            logger.debug("Payment Parameters: {}", params);

            // Create Stripe session
            Session session = Session.create(params);
            logger.debug("Stripe Session Created: {}", session.getId());

            // Create and save the payment
            Pagamento pagamento = Pagamento.builder()
                    .paymentId(session.getId())
                    .paymentType(PaymentType.SUBSCRIPTION)
                    .status(PaymentStatus.CREATED)
                    .amount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue())
                    .build();

            logger.debug("Saving Pagamento: {}", pagamento);
            pagamentoRepository.save(pagamento);

            // Associate the payment with the booking
            pagamento.setPrenotazione(prenotazione);
            logger.debug("Pagamento associated with Prenotazione: {}", prenotazione.getId());

            // Return success response
            return PaymentResponse.builder()
                    .status("success")
                    .paymentId(session.getId())
                    .checkoutUrl(session.getUrl())
                    .build();
        } catch (StripeException e) {
            logger.error("Stripe API Error during subscription creation: {}", e.getMessage(), e);
            throw new PaymentException("Errore durante la creazione dell'abbonamento: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error during subscription creation: {}", e.getMessage(), e);
            throw new PaymentException("Errore imprevisto durante la creazione dell'abbonamento: " + e.getMessage());
        }
    }

    @Override
    public PaymentResponse refundPayment(Pagamento pagamento) throws PaymentException {
        try {
            // Step 1: Retrieve the session using the sessionId stored in Pagamento
            logger.debug("Retrieving session with ID: {}", pagamento.getPaymentId());
            Session session = retrieveCheckoutSession(pagamento.getPaymentId());
            logger.debug("Retrieved session: {}", session.getId());

            // Step 2: Get the paymentIntentId from the session
            String paymentIntentId = session.getPaymentIntent();
            if (paymentIntentId == null) {
                throw new PaymentException("PaymentIntent non trovato per la sessione: " + session.getId());
            }
            logger.debug("Retrieved paymentIntentId: {}", paymentIntentId);

            // Step 3: Validate the amount
            if (pagamento.getAmount() == null || pagamento.getAmount() <= 0) {
                throw new PaymentException("Importo non valido per il rimborso: " + pagamento.getAmount());
            }

            // Step 4: Create a refund using the paymentIntentId
            RefundCreateParams params = RefundCreateParams.builder()
                    .setPaymentIntent(paymentIntentId)
                    .setAmount(pagamento.getAmount()) // Optional: Specify the amount for partial refunds
                    .build();

            logger.debug("Creating refund with params: {}", params);
            Refund refund = Refund.create(params);
            logger.debug("Refund created: {}", refund.getId());

            // Step 5: Update the payment status in your database
            pagamento.setStatus(PaymentStatus.REFUNDED);
            pagamentoRepository.save(pagamento);
            logger.debug("Pagamento aggiornato a REFUNDED: {}", pagamento.getId());

            // Step 6: Return a success response
            return PaymentResponse.builder()
                    .status("success")
                    .message("Rimborso completato")
                    .paymentId(refund.getId())
                    .build();
        } catch (StripeException e) {
            logger.error("Stripe API Error during refund: {}", e.getMessage(), e);
            throw new PaymentException("Errore durante il rimborso: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error during refund: {}", e.getMessage(), e);
            throw new PaymentException("Errore imprevisto durante il rimborso: " + e.getMessage());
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
                .addLineItem(createLineItem(prenotazione, type))
                .setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES).getEpochSecond())
                .build();
    }

    @Override
    public Pagamento getByPrenotazioneId(long id) {
        return pagamentoRepository.findByPrenotazioneId(id);
    }

    private SessionCreateParams.LineItem createLineItem(Prenotazione prenotazione, PaymentType type) {
        SessionCreateParams.LineItem.PriceData priceData;

        if (type == PaymentType.SUBSCRIPTION) {
            // Use recurring price for subscriptions
            priceData = SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency("eur")
                    .setUnitAmount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue())
                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                            .setName("Servizio Pulizie")
                            .setDescription("Prenotazione #" + prenotazione.getId())
                            .build())
                    .setRecurring(SessionCreateParams.LineItem.PriceData.Recurring.builder()
                            .setInterval(getRecurringInterval(prenotazione.getCadenza()))
                            .build())
                    .build();
        } else {
            // Use one-time price for one-time payments
            priceData = SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency("eur")
                    .setUnitAmount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue())
                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                            .setName("Servizio Pulizie")
                            .setDescription("Prenotazione #" + prenotazione.getId())
                            .build())
                    .build();
        }

        return SessionCreateParams.LineItem.builder()
                .setPriceData(priceData)
                .setQuantity(1L)
                .build();
    }

    private SessionCreateParams.LineItem.PriceData.Recurring.Interval getRecurringInterval(Cadenza cadenza) {
        SessionCreateParams.LineItem.PriceData.Recurring.Builder recurringBuilder =
                SessionCreateParams.LineItem.PriceData.Recurring.builder();

        switch (cadenza) {
            case SETTIMANALE:
                recurringBuilder.setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.WEEK)
                        .setIntervalCount(1L); // Weekly
                break;
            case BISETTIMANALE:
                recurringBuilder.setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.WEEK)
                        .setIntervalCount(2L); // Every 2 weeks
                break;
            case MENSILE:
                recurringBuilder.setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.MONTH)
                        .setIntervalCount(1L); // Monthly
                break;
            default:
                throw new IllegalArgumentException("Cadenza non supportata: " + cadenza);
        }

        return recurringBuilder.build().getInterval();
    }

    @Transactional
    public void deletePaymentAndBooking(String paymentId) {
        Optional<Pagamento> pagamento = pagamentoRepository.findByPaymentId(paymentId);
        if (pagamento.isPresent()) {
            Prenotazione prenotazione = pagamento.get().getPrenotazione();
            prenotazioneRepository.delete(prenotazione);
            pagamentoRepository.delete(pagamento.get());
        }
    }

    @Transactional
    public void successfulPayment(String paymentId) {
        // Retrieve the Checkout Session from Stripe using the session ID (paymentId)
        Session session = retrieveCheckoutSession(paymentId);

        // Find the payment record in your database
        Optional<Pagamento> pagamento = pagamentoRepository.findByPaymentId(paymentId);

        if (pagamento.isPresent()) {
            Pagamento payment = pagamento.get();

            // Check if the payment is for a subscription
            if (session.getSubscription() != null) {
                // This is a subscription payment
                // Update the paymentId to the subscription ID for future reference
                payment.setPaymentId(session.getSubscription());
            }

            payment.setStatus(PaymentStatus.COMPLETED);

            // Save the updated payment record
            pagamentoRepository.save(payment);
        } else {
            logger.error("Payment not found for paymentId: {}", paymentId);
        }
    }

    private Session retrieveCheckoutSession(String sessionId) {
        try {
            return Session.retrieve(sessionId);
        } catch (StripeException e) {
            logger.error("Error retrieving Checkout Session: {}", e.getMessage());
            throw new RuntimeException("Failed to retrieve Checkout Session", e);
        }
    }

    private Long toBigDecimalCents(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).longValue();
    }

    private BigDecimal fromCents(Long cents) {
        return BigDecimal.valueOf(cents, 2); // Scala automatica di 2
    }

}