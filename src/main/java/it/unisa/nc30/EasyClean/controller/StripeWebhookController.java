package it.unisa.nc30.EasyClean.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Invoice;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import it.unisa.nc30.EasyClean.service.PaymentAdapter;
import it.unisa.nc30.EasyClean.service.PrenotazioneService;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/stripe/webhook")
@Data
public class StripeWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(StripeWebhookController.class);
    private final PrenotazioneService prenotazioneService;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;
    private final PaymentAdapter paymentAdapter;

    public StripeWebhookController(PaymentAdapter paymentAdapter, PrenotazioneService prenotazioneService) {
        this.paymentAdapter = paymentAdapter;
        this.prenotazioneService = prenotazioneService;
    }

    @PostMapping(consumes = "application/json")
    public String handleWebhookEvent(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader) {
        // Log the raw payload and headers for debugging
        logger.debug("Raw payload: {}", payload);
        logger.debug("Stripe-Signature header: {}", sigHeader);

        // Verify the webhook secret
        if (webhookSecret == null || webhookSecret.isEmpty()) {
            logger.error("Webhook secret is null or empty");
            return "Webhook secret is null or empty";
        }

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
                case "checkout.session.completed":
                    handleCheckoutSessionCompleted(event);
                    break;
                case "checkout.session.expired":
                    handlePaymentIntentCanceled(event);
                    break;
                case "invoice.paid":
                    handleInvoicePaid(event);
                    break;
                    // TODO: abbonamento cancellato dall'utente da stripe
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
                            paymentAdapter.successfulPayment(sessionId);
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
                            paymentAdapter.deletePaymentAndBooking(sessionId);
                        },
                        () -> logger.error("PaymentIntent object is null or could not be deserialized")
                );
    }

    private void handleInvoicePaid(Event event) {
        logger.debug("Handling invoice: {}", event);

        event.getDataObjectDeserializer().getObject()
                .ifPresentOrElse(
                        stripeObject -> {
                            if (stripeObject instanceof Invoice invoice) {

                                // Skip processing if the invoice amount is 0
                                if (invoice.getAmountPaid() == 0) {
                                    logger.debug("Skipping invoice with 0 amount: {}", invoice.getId());
                                    return;
                                }

                                // Retrieve the subscription ID from the invoice
                                String subscriptionId = invoice.getSubscription();

                                if (subscriptionId != null && !subscriptionId.isEmpty()) {
                                    // Retrieve the subscription object to get the creation timestamp
                                    Subscription subscription = null;
                                    try {
                                        subscription = Subscription.retrieve(subscriptionId);
                                    } catch (StripeException e) {
                                        throw new RuntimeException(e);
                                    }
                                    long subscriptionStartDate = subscription.getCreated();
                                    long invoiceCreatedDate = invoice.getCreated();

                                    // Check if the invoice was created within a small time window after the subscription start
                                    if (Math.abs(invoiceCreatedDate - subscriptionStartDate) < 600) {
                                        logger.debug("First invoice paid for subscription: {}", subscriptionId);
                                        // Let it be or perform any necessary initialization
                                    } else {
                                        logger.debug("Subsequent invoice paid for subscription: {}", subscriptionId);
                                        // Call another method to handle the recurring payment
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