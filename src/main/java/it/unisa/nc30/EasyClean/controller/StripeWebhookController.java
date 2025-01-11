package it.unisa.nc30.EasyClean.controller;


import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import it.unisa.nc30.EasyClean.service.StripePaymentService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stripe/webhook")
@Data
public class StripeWebhookController {

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;
    private  StripePaymentService stripePaymentService;

    @PostMapping
    public String handleWebhookEvent(String payload, String sigHeader) {
        // Verify the signature and construct the event
        Event event = null;
        // TODO: 11/01/2025  finire di implementare il controller e cose di rimborso c'è poco da dire
        try {
            event = Webhook.constructEvent(
                    payload, sigHeader, webhookSecret
            );
        } catch (SignatureVerificationException e) {
            return "Webhook signature verification failed";
        }

        // Handle the event
        // This should be done asynchronously!
        switch (event.getType()) {
            case "payment_intent.succeeded":
                handlePaymentIntentSucceeded(event);
                break;
            case "payment_intent.payment_failed":
                handlePaymentIntentFailed(event);
                break;
            // Add more event types as needed
            default:
                // Unexpected event type
                return "Unexpected event type";
        }

        return "Success";
    }


    private void handlePaymentIntentSucceeded(Event event) {
        // Process payment intent succeeded event
        event.getDataObjectDeserializer().getObject()
                .ifPresent(paymentIntent -> {
                    String paymentIntentId = ((PaymentIntent) paymentIntent).getId();
                });
    }


    private void handlePaymentIntentFailed(Event event) {
        // Process payment intent succeeded event
        event.getDataObjectDeserializer().getObject()
                .ifPresent(paymentIntent -> {
                    String paymentIntentId = ((PaymentIntent) paymentIntent).getId();
                    stripePaymentService.delatePaymentAndPrenotation(paymentIntentId);
                });
    }

}