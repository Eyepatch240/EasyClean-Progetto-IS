package it.unisa.nc30.EasyClean.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import it.unisa.nc30.EasyClean.service.PaymentAdapter;
import it.unisa.nc30.EasyClean.service.StripePaymentAdapter;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stripe/webhook")
@Data
public class StripeWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(StripeWebhookController.class);

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;
    private final PaymentAdapter paymentAdapter;

    public StripeWebhookController(StripePaymentAdapter paymentAdapter) {
        this.paymentAdapter = paymentAdapter;
    }

    @PostMapping(consumes = "application/json")
    public String handleWebhookEvent(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader) {
        // Log the raw payload and headers for debugging
        logger.debug("Raw payload: {}", payload);
        logger.debug("Stripe-Signature header: {}", sigHeader);

        // Verify the signature and construct the event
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

        // Handle the event
        try {
            switch (event.getType()) {
                // Passa quando il pagamento e' completato con successo.
                case "checkout.session.completed":
                    handleCheckoutSessionCompleted(event);
                    break;
                case "checkout.session.canceled":
                    handlePaymentIntentCanceled(event);
                    break;
                case "invoice.paid":
                    handleInvoicePaid(event);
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

                            // Retrieve additional details if needed
                            String paymentIntentId = checkoutSession.getPaymentIntent();
                            Long amountTotal = checkoutSession.getAmountTotal();
                            String paymentStatus = checkoutSession.getPaymentStatus();

                            logger.debug("PaymentIntent ID: {}", paymentIntentId);
                            logger.debug("Amount Total: {}", amountTotal);
                            logger.debug("Payment Status: {}", paymentStatus);

                            // Call your service to handle the successful checkout session
                            PaymentAdapter.successfulPayment(sessionId);
                        },
                        () -> logger.error("Session object is null or could not be deserialized")
                );
    }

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
                            PaymentAdapter.deletePaymentAndBooking(sessionId);
                        },
                        () -> logger.error("PaymentIntent object is null or could not be deserialized")
                );
    }

    private void handleInvoicePaid(Event event) {
        // check per vedere se e la prima volta
        // crea prenotazione ricorrente
    }
}