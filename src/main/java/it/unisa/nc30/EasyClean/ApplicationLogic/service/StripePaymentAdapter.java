package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Invoice;
import com.stripe.model.InvoiceCollection;
import com.stripe.model.Refund;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.SubscriptionUpdateParams;
import com.stripe.param.checkout.SessionCreateParams;
import it.unisa.nc30.EasyClean.StorageLogic.model.*;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.StorageLogic.repo.PagamentoRepository;
import it.unisa.nc30.EasyClean.StorageLogic.repo.PrenotazioneRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class StripePaymentAdapter implements PaymentAdapter {

    private final PrenotazioneService prenotazioneService;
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
            pagamento.getPrenotazioni().add(prenotazione);
            prenotazione.setPagamento(pagamento);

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
            pagamento.getPrenotazioni().add(prenotazione);
            logger.debug("Pagamento associated with Prenotazione: {}", prenotazione.getId());

            prenotazione.setPagamento(pagamento);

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
        if (pagamento == null) {
            logger.error("Pagamento object is null");
            throw new PaymentException("Pagamento non trovato");
        }
        if (pagamento.getPaymentId() == null) {
            logger.error("PaymentId is null for Pagamento: {}", pagamento.getId());
            throw new PaymentException("PaymentId non trovato");
        }

        try {
            // Set the Stripe API key
            Stripe.apiKey = stripeSecretKey;

            // Step 1: Determine if the payment is for a subscription or a one-time payment
            if (pagamento.getPaymentType() == PaymentType.SUBSCRIPTION) {
                // This is a subscription payment
                logger.debug("Refunding subscription payment for paymentId: {}", pagamento.getPaymentId());

                // Retrieve the subscription directly using the subscription ID (stored as paymentId)
                Subscription subscription = Subscription.retrieve(pagamento.getPaymentId());

                // Refund the last invoice and cancel the subscription
                refundLastInvoiceAndCancelSubscription(subscription);

                // Update the payment status in your database
                pagamento.setStatus(PaymentStatus.REFUNDED);
                pagamentoRepository.save(pagamento);
                logger.debug("Pagamento aggiornato a REFUNDED: {}", pagamento.getId());

                // Return a success response
                return PaymentResponse.builder()
                        .status("success")
                        .message("Rimborso completato per l'abbonamento")
                        .paymentId(subscription.getId())
                        .build();
            } else {
                // This is a one-time payment
                logger.debug("Refunding one-time payment for paymentId: {}", pagamento.getPaymentId());

                // Step 2: Retrieve the session using the sessionId stored in Pagamento
                Session session = retrieveCheckoutSession(pagamento.getPaymentId());
                if (session == null) {
                    logger.error("Failed to retrieve session for paymentId: {}", pagamento.getPaymentId());
                    throw new PaymentException("Sessione non trovata per il pagamento: " + pagamento.getPaymentId());
                }
                logger.debug("Retrieved session: {}", session.getId());

                // Step 3: Get the paymentIntentId from the session
                String paymentIntentId = session.getPaymentIntent();
                if (paymentIntentId == null) {
                    logger.error("PaymentIntent not found for session: {}", session.getId());
                    throw new PaymentException("PaymentIntent non trovato per la sessione: " + session.getId());
                }
                logger.debug("Retrieved paymentIntentId: {}", paymentIntentId);

                // Step 4: Validate the amount
                if (pagamento.getAmount() == null || pagamento.getAmount() <= 0) {
                    logger.error("Invalid amount for refund: {}", pagamento.getAmount());
                    throw new PaymentException("Importo non valido per il rimborso: " + pagamento.getAmount());
                }

                // Step 5: Create a refund using the paymentIntentId
                RefundCreateParams params = RefundCreateParams.builder()
                        .setPaymentIntent(paymentIntentId)
                        .setAmount(pagamento.getAmount()) // Optional: Specify the amount for partial refunds
                        .build();

                logger.debug("Creating refund with params: {}", params);
                Refund refund = Refund.create(params);
                logger.debug("Refund created: {}", refund.getId());

                // Step 6: Update the payment status in your database
                pagamento.setStatus(PaymentStatus.REFUNDED);
                pagamentoRepository.save(pagamento);
                logger.debug("Pagamento aggiornato a REFUNDED: {}", pagamento.getId());

                // Step 7: Return a success response
                return PaymentResponse.builder()
                        .status("success")
                        .message("Rimborso completato")
                        .paymentId(refund.getId())
                        .build();
            }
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

    @Override
    public Pagamento getByPrenotazioneId(long id) {
        return pagamentoRepository.findByPrenotazioneId(id).orElseThrow();
    }

    private SessionCreateParams createPaymentParams(Prenotazione prenotazione, PaymentType type) {
        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .setMode(type == PaymentType.ONE_TIME ?
                        SessionCreateParams.Mode.PAYMENT :
                        SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl("https://localhost:5173/successPage")
                .setCancelUrl("https://localhost:5173/errorPage")
                .addLineItem(createLineItem(prenotazione, type))
                .setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES).getEpochSecond());

        return builder.build();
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
            List<Prenotazione> prenotazioni = (List<Prenotazione>) pagamento.get().getPrenotazioni();
            prenotazioneRepository.delete(prenotazioni.getFirst());
            pagamentoRepository.delete(pagamento.get());
        }
    }

    @Transactional
    public void successfulPayment(String paymentId) {
        Stripe.apiKey = stripeSecretKey;

        // Retrieve the Checkout Session from Stripe using the session ID (paymentId)
        Session session = retrieveCheckoutSession(paymentId);

        // Find the payment record in your database
        Optional<Pagamento> pagamento = pagamentoRepository.findByPaymentId(paymentId);

        if (pagamento.isPresent()) {
            Pagamento payment = pagamento.get();

            // Check if the payment is for a subscription
            if (session.getSubscription() != null) {
                // This is a subscription payment
                String subscriptionId = session.getSubscription();

                // Update the paymentId to the subscription ID for future reference
                payment.setPaymentId(subscriptionId);

                try {
                    // Retrieve the subscription details from Stripe
                    Subscription subscription = Subscription.retrieve(subscriptionId);

                    // Find associated bookings (prenotazioni) for this payment
                    List<Prenotazione> prenotazioni = pagamentoRepository.findPrenotazioniByPagamentoId(payment.getId());

                    // Tweak the subscription based on the first booking (if any)
                    if (!prenotazioni.isEmpty()) {
                        tweakSubscription(subscription, prenotazioni.getFirst());
                    }

                } catch (StripeException e) {
                    throw new RuntimeException("Failed to retrieve subscription details", e);
                }
            }

            // Update the payment status to COMPLETED
            payment.setStatus(PaymentStatus.COMPLETED);

            // Save the updated payment record
            pagamentoRepository.save(payment);
        } else {
            logger.error("Payment not found for paymentId: {}", paymentId);
        }
    }

    @Override
    public void successfulRecurringPayment(String paymentId) {
        Stripe.apiKey = stripeSecretKey;

        try {
            // Step 1: Retrieve the payment and associated prenotazioni
            Pagamento pagamento = pagamentoRepository.findByPaymentId(paymentId)
                    .orElseThrow(() -> new RuntimeException("Pagamento non trovato per paymentId: " + paymentId));

            List<Prenotazione> prenotazioni = pagamentoRepository.findPrenotazioniByPagamentoId(pagamento.getId());
            if (prenotazioni.isEmpty()) {
                throw new RuntimeException("Nessuna prenotazione trovata per il pagamento: " + pagamento.getId());
            }

            Prenotazione prenotazione = prenotazioni.getFirst();

            // Step 2: Create recurrence and calculate postponeDays
            int postponeDays = prenotazioneService.createRecurrence(prenotazione);

            // Step 3: Retrieve the subscription
            Subscription subscription = Subscription.retrieve(paymentId);

            if (postponeDays > 7) {
                // Step 4: Refund the last invoice and cancel the subscription
                refundLastInvoiceAndCancelSubscription(subscription);
            } else {
                // Step 5: Update the billing cycle anchor and set prorations
                updateBillingCycleAnchor(subscription, postponeDays, prenotazione.getCadenza());
                logger.debug("Booking postponed by {} days", postponeDays);
            }
        } catch (StripeException e) {
            throw new RuntimeException("Errore durante il pagamento ricorrente: " + e.getMessage(), e);
        }
    }

    private void refundLastInvoiceAndCancelSubscription(Subscription subscription) throws StripeException {
        Stripe.apiKey = stripeSecretKey;

        // Step 1: Retrieve all invoices for the subscription
        Map<String, Object> invoiceParams = new HashMap<>();
        invoiceParams.put("subscription", subscription.getId());
        InvoiceCollection invoices = Invoice.list(invoiceParams);

        // Step 2: Find the latest non-zero invoice
        Invoice latestNonZeroInvoice = null;
        for (Invoice invoice : invoices.getData()) {
            if (invoice.getAmountDue() > 0) {
                latestNonZeroInvoice = invoice;
                break; // Stop at the first non-zero invoice (latest one)
            }
        }

        if (latestNonZeroInvoice == null) {
            throw new RuntimeException("Nessuna invoice con importo diverso da 0 trovata per la subscription: " + subscription.getId());
        }

        // Step 3: Retrieve the payment intent or charge from the invoice
        String paymentIntentId = latestNonZeroInvoice.getPaymentIntent();

        if (paymentIntentId == null) {
            throw new RuntimeException("Nessun payment intent trovato per l'invoice: " + latestNonZeroInvoice.getId());
        }

        // Step 4: Create a refund for the payment intent
        RefundCreateParams refundParams = RefundCreateParams.builder()
            .setPaymentIntent(paymentIntentId)
            .build();

        Refund.create(refundParams);

        // Step 5: Cancel the subscription
        Subscription canceledSubscription = subscription.cancel();
        logger.debug("Subscription cancellata: {}", canceledSubscription.getId());
    }

    private void updateBillingCycleAnchor(Subscription subscription, int postponeDays, Cadenza cadenza) throws StripeException {
        Stripe.apiKey = stripeSecretKey;

        int ggCadenza;
        switch (cadenza) {
            case SETTIMANALE -> ggCadenza = 7;
            case BISETTIMANALE -> ggCadenza = 14;
            case MENSILE -> ggCadenza = 30;
            default -> throw new IllegalArgumentException("Unsupported cadenza: " + cadenza);
        }

        // Calculate the new trial end date: 2 days before the next booking
        Instant newTrialEnd = Instant.now()
                .plus(postponeDays, ChronoUnit.DAYS) // Add postponeDays to today
                .plus(ggCadenza, ChronoUnit.DAYS);

        // Update the subscription with the new trial end date
        SubscriptionUpdateParams updateParams = SubscriptionUpdateParams.builder()
                .setTrialEnd(newTrialEnd.getEpochSecond()) // Set the new trial end date
                .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.NONE) // Avoid proration
                .build();

        Subscription updatedSubscription = subscription.update(updateParams);
        logger.debug("New trial end set to: {}", updatedSubscription.getTrialEnd());
    }

    private void tweakSubscription(Subscription subscription, Prenotazione prenotazione) throws StripeException {
        Stripe.apiKey = stripeSecretKey;

        // Get the first booking date
        LocalDateTime firstBookingDate = prenotazione.getDataEOra();

        int cadenceDays;
        switch (prenotazione.getCadenza()) {
            case Cadenza.SETTIMANALE:
                cadenceDays = 7;
                break;
            case Cadenza.BISETTIMANALE:
                cadenceDays = 14;
                break;
            case Cadenza.MENSILE:
                cadenceDays = 30; // Approximate for a month
                break;
            default:
                throw new IllegalArgumentException("Invalid cadence type.");
        }

        // Calculate the next booking date based on the cadence
        LocalDateTime nextBookingDate = firstBookingDate.plusDays(cadenceDays);

        // Calculate the number of days between today and the next booking date
        long daysUntilNextBooking = ChronoUnit.DAYS.between(
                Instant.now().atZone(ZoneOffset.UTC).toLocalDate(),
                nextBookingDate.toLocalDate()
        );

        if (daysUntilNextBooking <= cadenceDays) {
            // If the next booking is within the cadence, use billing_cycle_anchor
            long billingCycleAnchor = nextBookingDate
                    .minusDays(2) // 2 days before the next booking
                    .atZone(ZoneOffset.UTC) // Convert to UTC
                    .toEpochSecond(); // Convert to Unix timestamp (seconds)

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("billing_cycle_anchor", billingCycleAnchor);
            parameters.put("proration_behavior", "none");

            Subscription updatedSubscription = subscription.update(parameters);
            logger.debug("Updated subscription with billing_cycle_anchor: {}", updatedSubscription.getBillingCycleAnchor());
        } else {
            // If the next booking is beyond the cadence, use trial period
            long trialEnd = nextBookingDate
                    .minusDays(2) // 2 days before the next booking
                    .atZone(ZoneOffset.UTC) // Convert to UTC
                    .toEpochSecond(); // Convert to Unix timestamp (seconds)

            SubscriptionUpdateParams updateParams = SubscriptionUpdateParams.builder()
                    .setTrialEnd(trialEnd)
                    .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.NONE)
                    .build();

            Subscription updatedSubscription = subscription.update(updateParams);
            logger.debug("Updated subscription with trial_end: {}", updatedSubscription.getTrialEnd());
        }
    }

    @Override
    public List<Prenotazione> getByPagamento_id(long id){
        return pagamentoRepository.findPrenotazioniByPagamentoId(id);
    }

    @Override
    public Optional<Pagamento> findByPaymentId(String sessionId) {
        return pagamentoRepository.findByPaymentId(sessionId);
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