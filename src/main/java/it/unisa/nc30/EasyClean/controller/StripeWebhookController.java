package it.unisa.nc30.EasyClean.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import it.unisa.nc30.EasyClean.service.StripePaymentService;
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
    private StripePaymentService stripePaymentService;

    @PostMapping
    public String handleWebhookEvent(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader) {
        // Log the payload and headers for debugging
        logger.debug("Received webhook payload: {}", payload);
        logger.debug("Received Stripe-Signature header: {}", sigHeader);

        // Verify the signature and construct the event
        Event event = null;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            logger.debug("Webhook event constructed successfully: {}", event.getType());
        } catch (SignatureVerificationException e) {
            logger.error("Webhook signature verification failed: {}", e.getMessage());
            return "Webhook signature verification failed";
        }

        // Handle the event
        switch (event.getType()) {
            case "payment_intent.succeeded":
                handlePaymentIntentSucceeded(event);
                break;
            case "payment_intent.payment_failed":
                handlePaymentIntentFailed(event);
                break;
            default:
                logger.warn("Unexpected event type: {}", event.getType());
                return "Unexpected event type";
        }

        return "Success";
    }

    private void handlePaymentIntentSucceeded(Event event) {
        event.getDataObjectDeserializer().getObject()
                .ifPresent(paymentIntent -> {
                    String paymentIntentId = ((PaymentIntent) paymentIntent).getId();
                    logger.debug("Handling payment_intent.succeeded for ID: {}", paymentIntentId);
                    stripePaymentService.successfulPayment(paymentIntentId);
                });
    }

    private void handlePaymentIntentFailed(Event event) {
        event.getDataObjectDeserializer().getObject()
                .ifPresent(paymentIntent -> {
                    String paymentIntentId = ((PaymentIntent) paymentIntent).getId();
                    logger.debug("Handling payment_intent.payment_failed for ID: {}", paymentIntentId);
                    stripePaymentService.delatePaymentAndPrenotation(paymentIntentId);
                });
    }
}