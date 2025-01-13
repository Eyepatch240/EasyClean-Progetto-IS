package it.unisa.nc30.EasyClean.ApplicationLogic.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Invoice;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.PaymentAdapter;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.PrenotazioneService;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller per gestire gli eventi webhook di Stripe.
 * Questo controller riceve e processa gli eventi inviati da Stripe,
 * come pagamenti completati, fatture pagate, ecc.
 */
@RestController
@RequestMapping("/stripe/webhook")
@Data
public class StripeWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(StripeWebhookController.class);
    private final PrenotazioneService prenotazioneService;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret; // Segreto per verificare la firma degli eventi Stripe
    private final PaymentAdapter paymentAdapter;

    /**
     * Costruttore per inizializzare il controller con i servizi necessari.
     *
     * @param paymentAdapter Adapter per gestire i pagamenti.
     * @param prenotazioneService Servizio per gestire le prenotazioni.
     */
    public StripeWebhookController(PaymentAdapter paymentAdapter, PrenotazioneService prenotazioneService) {
        this.paymentAdapter = paymentAdapter;
        this.prenotazioneService = prenotazioneService;
    }

    /**
     * Endpoint per gestire gli eventi webhook inviati da Stripe.
     *
     * @param payload Il corpo della richiesta in formato JSON.
     * @param sigHeader L'intestazione "Stripe-Signature" per verificare l'autenticità dell'evento.
     * @return Una stringa che indica l'esito della gestione dell'evento.
     */
    @PostMapping(consumes = "application/json")
    public String handleWebhookEvent(@RequestBody String payload,
                                     @RequestHeader("Stripe-Signature") String sigHeader) {
        // Log del payload e dell'header per debug
        logger.debug("Raw payload: {}", payload);
        logger.debug("Stripe-Signature header: {}", sigHeader);

        // Verifica che il segreto del webhook sia configurato
        if (webhookSecret == null || webhookSecret.isEmpty()) {
            logger.error("Webhook secret is null or empty");
            return "Webhook secret is null or empty";
        }

        // Verifica la firma e costruisce l'evento
        Event event = null;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            logger.debug("Webhook event constructed successfully: {}", event.getType());
        } catch (SignatureVerificationException e) {
            logger.error("Webhook signature verification failed: {}", e.getMessage());
            return "Webhook signature verification failed";
        } catch (Exception e) {
            logger.error("Unexpected error while constructing event: {}", e.getMessage());
            return "Unexpected error";
        }

        // Gestione dell'evento in base al tipo
        try {
            switch (event.getType()) {
                case "checkout.session.completed":
                    handleCheckoutSessionCompleted(event); // Gestione pagamento completato
                    break;
                case "invoice.paid":
                    handleInvoicePaid(event); // Gestione fattura pagata
                    break;
                case "checkout.session.expired":
                    handlePaymentIntentCanceled(event); // Gestione pagamento annullato
                    break;
                case "payment_intent.canceled":
                    handlePaymentIntentCanceled(event);
                    break;
                default:
                    logger.warn("Unexpected event type: {}", event.getType());
                    return "Unexpected event type";
            }
        } catch (Exception e) {
            logger.error("Error handling event type {}: {}", event.getType(), e.getMessage());
            return "Error handling event";
        }

        return "Success";
    }

    /**
     * Gestisce l'evento "checkout.session.completed", ovvero quando un pagamento è stato completato con successo.
     *
     * @param event L'evento Stripe contenente i dettagli della sessione di checkout.
     */
    private void handleCheckoutSessionCompleted(Event event) {
        logger.debug("Handling checkout.session.completed event: {}", event);

        event.getDataObjectDeserializer().getObject()
                .ifPresentOrElse(
                        session -> {
                            Session checkoutSession = (Session) session;
                            String sessionId = checkoutSession.getId();

                            if (sessionId == null || sessionId.isEmpty()) {
                                logger.error("Session ID is null or empty");
                                return;
                            }

                            logger.debug("Processing checkout session with ID: {}", sessionId);

                            // Recupera ulteriori dettagli se necessario
                            String paymentIntentId = checkoutSession.getPaymentIntent();
                            Long amountTotal = checkoutSession.getAmountTotal();
                            String paymentStatus = checkoutSession.getPaymentStatus();

                            logger.debug("PaymentIntent ID: {}", paymentIntentId);
                            logger.debug("Amount Total: {}", amountTotal);
                            logger.debug("Payment Status: {}", paymentStatus);

                            // Chiama il servizio per gestire il pagamento completato
                            paymentAdapter.successfulPayment(sessionId);
                        },
                        () -> logger.error("Session object is null or could not be deserialized")
                );
    }

    /**
     * Gestisce gli eventi "checkout.session.expired" e "payment_intent.canceled",
     * ovvero quando un pagamento è stato annullato o è scaduto.
     *
     * @param event L'evento Stripe contenente i dettagli della sessione di checkout.
     */
    private void handlePaymentIntentCanceled(Event event) {
        logger.debug("Handling canceled payments: {}", event);

        event.getDataObjectDeserializer().getObject()
                .ifPresentOrElse(
                        session -> {
                            Session checkoutSession = (Session) session;
                            String sessionId = checkoutSession.getId();

                            if (sessionId == null || sessionId.isEmpty()) {
                                logger.error("Session ID is null or empty");
                                return;
                            }

                            logger.debug("Handling payment_intent.payment_failed for ID: {}", checkoutSession);
                            // Chiama il servizio per eliminare il pagamento e la prenotazione associata
                            paymentAdapter.deletePaymentAndBooking(sessionId);
                        },
                        () -> logger.error("PaymentIntent object is null or could not be deserialized")
                );
    }

    /**
     * Gestisce l'evento "invoice.paid", ovvero quando una fattura è stata pagata.
     *
     * @param event L'evento Stripe contenente i dettagli della fattura.
     */
    private void handleInvoicePaid(Event event) {
        logger.debug("Handling invoice: {}", event);

        event.getDataObjectDeserializer().getObject()
                .ifPresentOrElse(
                        stripeObject -> {
                            if (stripeObject instanceof Invoice invoice) {

                                // Salta l'elaborazione se l'importo della fattura è 0
                                if (invoice.getAmountPaid() == 0) {
                                    logger.debug("Skipping invoice with 0 amount: {}", invoice.getId());
                                    return;
                                }

                                // Recupera l'ID della sottoscrizione dalla fattura
                                String subscriptionId = invoice.getSubscription();

                                if (subscriptionId != null && !subscriptionId.isEmpty()) {
                                    // Recupera l'oggetto sottoscrizione per ottenere la data di creazione
                                    Subscription subscription = null;
                                    try {
                                        subscription = Subscription.retrieve(subscriptionId);
                                    } catch (StripeException e) {
                                        throw new RuntimeException(e);
                                    }
                                    long subscriptionStartDate = subscription.getCreated();
                                    long invoiceCreatedDate = invoice.getCreated();

                                    // Controlla se la fattura è stata creata poco dopo l'inizio della sottoscrizione
                                    if (Math.abs(invoiceCreatedDate - subscriptionStartDate) < 600) {
                                        logger.debug("First invoice paid for subscription: {}", subscriptionId);
                                        // Non fare nulla o esegui eventuali inizializzazioni necessarie
                                    } else {
                                        logger.debug("Subsequent invoice paid for subscription: {}", subscriptionId);
                                        // Chiama un altro metodo per gestire il pagamento ricorrente
                                        paymentAdapter.successfulRecurringPayment(subscriptionId);
                                    }
                                } else {
                                    logger.error("Invoice does not have a subscription ID: {}", invoice.getId());
                                }
                            } else {
                                logger.error("Event object is not an Invoice: {}", stripeObject.getClass().getSimpleName());
                            }
                        },
                        () -> logger.error("Invoice object is null or could not be deserialized")
                );
    }
}