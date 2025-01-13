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

    // Servizio per la gestione delle prenotazioni
    private final PrenotazioneService prenotazioneService;

    // Chiave segreta di Stripe, configurata tramite application.properties
    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    // Repository per la gestione dei pagamenti
    private final PagamentoRepository pagamentoRepository;

    // Repository per la gestione delle prenotazioni
    private final PrenotazioneRepository prenotazioneRepository;

    // Logger per tracciare le operazioni e gli errori
    private static final Logger logger = LoggerFactory.getLogger(StripePaymentAdapter.class);


    @Override
    public PaymentResponse createOneTimePayment(Prenotazione prenotazione) throws PaymentException {
        try {
            // Imposta la chiave segreta di Stripe
            Stripe.apiKey = stripeSecretKey;

            // Crea una sessione di pagamento su Stripe utilizzando i parametri generati
            Session session = Session.create(createPaymentParams(prenotazione, PaymentType.ONE_TIME));

            // Crea un oggetto Pagamento per memorizzare i dettagli del pagamento
            Pagamento pagamento = Pagamento.builder()
                    .paymentId(session.getId()) // ID della sessione di pagamento
                    .paymentType(PaymentType.ONE_TIME) // Tipo di pagamento (una tantum)
                    .status(PaymentStatus.CREATED) // Stato iniziale del pagamento
                    .amount(toBigDecimalCents(prenotazione.getCosto())) // Importo convertito in centesimi
                    .build();

            // Salva il pagamento nel database
            pagamentoRepository.save(pagamento);

            // Associa il pagamento alla prenotazione
            pagamento.getPrenotazioni().add(prenotazione);
            prenotazione.setPagamento(pagamento);

            // Restituisce una risposta di successo con i dettagli del pagamento
            return PaymentResponse.builder()
                    .status("success") // Stato del pagamento
                    .paymentId(session.getId()) // ID del pagamento
                    .checkoutUrl(session.getUrl()) // URL di checkout per completare il pagamento
                    .build();

        } catch (StripeException e) {
            // Gestisce gli errori specifici di Stripe
            logger.error("Errore durante la creazione del pagamento: {}", e.getMessage(), e);
            throw new PaymentException("Errore durante la creazione del pagamento");
        }
    }

    @Override
    public PaymentResponse createSubscription(Prenotazione prenotazione) throws PaymentException {
        try {
        // Log per tracciare l'inizio della creazione di una sottoscrizione
        logger.debug("Creazione di una sottoscrizione per la Prenotazione: {}", prenotazione.getId());

        // Verifica che la chiave segreta di Stripe sia configurata
            if (stripeSecretKey == null || stripeSecretKey.isEmpty()) {
            throw new PaymentException("La chiave API di Stripe non è configurata");
            }

        // Imposta la chiave segreta di Stripe per l'API
            Stripe.apiKey = stripeSecretKey;
        logger.debug("Utilizzo della chiave API di Stripe: {}", stripeSecretKey);

        // Genera i parametri per il pagamento della sottoscrizione
            SessionCreateParams params = createPaymentParams(prenotazione, PaymentType.SUBSCRIPTION);
        logger.debug("Parametri di pagamento generati: {}", params);

        // Crea una sessione di pagamento su Stripe
            Session session = Session.create(params);
        logger.debug("Sessione Stripe creata con ID: {}", session.getId());

        // Crea un oggetto Pagamento per memorizzare i dettagli della sottoscrizione
            Pagamento pagamento = Pagamento.builder()
                .paymentId(session.getId()) // ID della sessione di pagamento
                .paymentType(PaymentType.SUBSCRIPTION) // Tipo di pagamento (sottoscrizione)
                .status(PaymentStatus.CREATED) // Stato iniziale del pagamento
                .amount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue()) // Importo convertito in centesimi
                    .build();

        // Salva il pagamento nel database
        logger.debug("Salvataggio del Pagamento: {}", pagamento);
            pagamentoRepository.save(pagamento);

        // Associa il pagamento alla prenotazione
            pagamento.getPrenotazioni().add(prenotazione);
        logger.debug("Pagamento associato alla Prenotazione: {}", prenotazione.getId());

            prenotazione.setPagamento(pagamento);

        // Restituisce una risposta di successo con i dettagli del pagamento
            return PaymentResponse.builder()
                .status("success") // Stato del pagamento
                .paymentId(session.getId()) // ID del pagamento
                .checkoutUrl(session.getUrl()) // URL di checkout per completare il pagamento
                    .build();

        } catch (StripeException e) {
        // Gestisce gli errori specifici di Stripe
        logger.error("Errore API di Stripe durante la creazione della sottoscrizione: {}", e.getMessage(), e);
        throw new PaymentException("Errore durante la creazione della sottoscrizione: " + e.getMessage());
        } catch (Exception e) {
        // Gestisce eventuali errori imprevisti
        logger.error("Errore imprevisto durante la creazione della sottoscrizione: {}", e.getMessage(), e);
        throw new PaymentException("Errore imprevisto durante la creazione della sottoscrizione: " + e.getMessage());
        }
    }

    @Override
    public PaymentResponse refundPayment(Pagamento pagamento) throws PaymentException {
    // Verifica se l'oggetto Pagamento è nullo
        if (pagamento == null) {
            logger.error("Pagamento object is null");
            throw new PaymentException("Pagamento non trovato");
        }
    // Verifica se il paymentId è nullo
        if (pagamento.getPaymentId() == null) {
            logger.error("PaymentId is null for Pagamento: {}", pagamento.getId());
            throw new PaymentException("PaymentId non trovato");
        }

        try {
        // Imposta la chiave segreta di Stripe per l'API
            Stripe.apiKey = stripeSecretKey;

        // Passo 1: Determina se il pagamento è per una sottoscrizione o un pagamento una tantum
            if (pagamento.getPaymentType() == PaymentType.SUBSCRIPTION) {
            // Questo è un pagamento per una sottoscrizione
                logger.debug("Refunding subscription payment for paymentId: {}", pagamento.getPaymentId());

            // Recupera la sottoscrizione direttamente utilizzando l'ID della sottoscrizione (memorizzato come paymentId)
                Subscription subscription = Subscription.retrieve(pagamento.getPaymentId());

            // Rimborsa l'ultima fattura e cancella la sottoscrizione
                refundLastInvoiceAndCancelSubscription(subscription);

            // Aggiorna lo stato del pagamento nel database
                pagamento.setStatus(PaymentStatus.REFUNDED);
                pagamentoRepository.save(pagamento);
                logger.debug("Pagamento aggiornato a REFUNDED: {}", pagamento.getId());

            // Restituisce una risposta di successo
                return PaymentResponse.builder()
                        .status("success")
                        .message("Rimborso completato per l'abbonamento")
                        .paymentId(subscription.getId())
                        .build();
            } else {
            // Questo è un pagamento una tantum
                logger.debug("Refunding one-time payment for paymentId: {}", pagamento.getPaymentId());

            // Passo 2: Recupera la sessione utilizzando il sessionId memorizzato in Pagamento
                Session session = retrieveCheckoutSession(pagamento.getPaymentId());
                if (session == null) {
                    logger.error("Failed to retrieve session for paymentId: {}", pagamento.getPaymentId());
                    throw new PaymentException("Sessione non trovata per il pagamento: " + pagamento.getPaymentId());
                }
                logger.debug("Retrieved session: {}", session.getId());

            // Passo 3: Ottieni il paymentIntentId dalla sessione
                String paymentIntentId = session.getPaymentIntent();
                if (paymentIntentId == null) {
                    logger.error("PaymentIntent not found for session: {}", session.getId());
                    throw new PaymentException("PaymentIntent non trovato per la sessione: " + session.getId());
                }
                logger.debug("Retrieved paymentIntentId: {}", paymentIntentId);

            // Passo 4: Valida l'importo
                if (pagamento.getAmount() == null || pagamento.getAmount() <= 0) {
                    logger.error("Invalid amount for refund: {}", pagamento.getAmount());
                    throw new PaymentException("Importo non valido per il rimborso: " + pagamento.getAmount());
                }

            // Passo 5: Crea un rimborso utilizzando il paymentIntentId
                RefundCreateParams params = RefundCreateParams.builder()
                        .setPaymentIntent(paymentIntentId)
                    .setAmount(pagamento.getAmount()) // Opzionale: Specifica l'importo per rimborsi parziali
                        .build();

                logger.debug("Creating refund with params: {}", params);
                Refund refund = Refund.create(params);
                logger.debug("Refund created: {}", refund.getId());

            // Passo 6: Aggiorna lo stato del pagamento nel database
                pagamento.setStatus(PaymentStatus.REFUNDED);
                pagamentoRepository.save(pagamento);
                logger.debug("Pagamento aggiornato a REFUNDED: {}", pagamento.getId());

            // Passo 7: Restituisce una risposta di successo
                return PaymentResponse.builder()
                        .status("success")
                        .message("Rimborso completato")
                        .paymentId(refund.getId())
                        .build();
            }
        } catch (StripeException e) {
        // Gestisce gli errori specifici di Stripe
            logger.error("Stripe API Error during refund: {}", e.getMessage(), e);
            throw new PaymentException("Errore durante il rimborso: " + e.getMessage());
        } catch (Exception e) {
        // Gestisce eventuali errori imprevisti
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
    // Costruisce i parametri per la sessione di pagamento
        SessionCreateParams.Builder builder = SessionCreateParams.builder()
            // Imposta la modalità di pagamento: PAYMENT per pagamenti una tantum, SUBSCRIPTION per sottoscrizioni
                .setMode(type == PaymentType.ONE_TIME ?
                        SessionCreateParams.Mode.PAYMENT :
                        SessionCreateParams.Mode.SUBSCRIPTION)
            // URL a cui l'utente verrà reindirizzato in caso di pagamento riuscito
                .setSuccessUrl("https://localhost:5173/successPage")
            // URL a cui l'utente verrà reindirizzato in caso di annullamento del pagamento
                .setCancelUrl("https://localhost:5173/errorPage")
            // Aggiunge un elemento alla linea di pagamento (line item) con i dettagli del servizio
                .addLineItem(createLineItem(prenotazione, type))
            // Imposta la scadenza della sessione di pagamento a 30 minuti dalla creazione
                .setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES).getEpochSecond());

    // Restituisce i parametri configurati
        return builder.build();
    }


    private SessionCreateParams.LineItem createLineItem(Prenotazione prenotazione, PaymentType type) {
        SessionCreateParams.LineItem.PriceData priceData;

        if (type == PaymentType.SUBSCRIPTION) {
        // Configura il prezzo per una sottoscrizione ricorrente
            priceData = SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency("eur") // Valuta: Euro
                // Converte l'importo in centesimi (Stripe richiede l'importo in centesimi)
                    .setUnitAmount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue())
                // Configura i dettagli del prodotto/servizio
                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName("Servizio Pulizie") // Nome del servizio
                        .setDescription("Prenotazione #" + prenotazione.getId()) // Descrizione con ID prenotazione
                            .build())
                // Configura la ricorrenza del pagamento (es. settimanale, mensile)
                    .setRecurring(SessionCreateParams.LineItem.PriceData.Recurring.builder()
                        .setInterval(getRecurringInterval(prenotazione.getCadenza())) // Imposta l'intervallo di ricorrenza
                            .build())
                    .build();
        } else {
        // Configura il prezzo per un pagamento una tantum
            priceData = SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency("eur") // Valuta: Euro
                // Converte l'importo in centesimi
                    .setUnitAmount(prenotazione.getCosto().multiply(BigDecimal.valueOf(100)).longValue())
                // Configura i dettagli del prodotto/servizio
                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName("Servizio Pulizie") // Nome del servizio
                        .setDescription("Prenotazione #" + prenotazione.getId()) // Descrizione con ID prenotazione
                            .build())
                    .build();
        }

    // Restituisce l'elemento della linea di pagamento configurato
        return SessionCreateParams.LineItem.builder()
            .setPriceData(priceData) // Imposta i dettagli del prezzo
            .setQuantity(1L) // Quantità: 1 (un solo servizio per prenotazione)
                .build();
    }


    private SessionCreateParams.LineItem.PriceData.Recurring.Interval getRecurringInterval(Cadenza cadenza) {
        // Costruisce un oggetto per configurare l'intervallo di ricorrenza
        SessionCreateParams.LineItem.PriceData.Recurring.Builder recurringBuilder =
                SessionCreateParams.LineItem.PriceData.Recurring.builder();

        // Configura l'intervallo di ricorrenza in base alla cadenza specificata
        switch (cadenza) {
            case SETTIMANALE:
                // Imposta l'intervallo a "settimanale" con un conteggio di 1 (ogni settimana)
                recurringBuilder.setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.WEEK)
                        .setIntervalCount(1L); // Ogni settimana
                break;
            case BISETTIMANALE:
                // Imposta l'intervallo a "settimanale" con un conteggio di 2 (ogni 2 settimane)
                recurringBuilder.setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.WEEK)
                        .setIntervalCount(2L); // Ogni 2 settimane
                break;
            case MENSILE:
                // Imposta l'intervallo a "mensile" con un conteggio di 1 (ogni mese)
                recurringBuilder.setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.MONTH)
                        .setIntervalCount(1L); // Ogni mese
                break;
            default:
                // Lancia un'eccezione se la cadenza non è supportata
                throw new IllegalArgumentException("Cadenza non supportata: " + cadenza);
        }

        // Restituisce l'intervallo di ricorrenza configurato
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
    // Imposta la chiave segreta di Stripe per l'API
        Stripe.apiKey = stripeSecretKey;

    // Recupera la sessione di pagamento da Stripe utilizzando l'ID della sessione (paymentId)
        Session session = retrieveCheckoutSession(paymentId);

    // Trova il record del pagamento nel database
        Optional<Pagamento> pagamento = pagamentoRepository.findByPaymentId(paymentId);

        if (pagamento.isPresent()) {
            Pagamento payment = pagamento.get();

        // Verifica se il pagamento è per una sottoscrizione
            if (session.getSubscription() != null) {
            // Questo è un pagamento per una sottoscrizione
                String subscriptionId = session.getSubscription();

            // Aggiorna il paymentId con l'ID della sottoscrizione per riferimenti futuri
                payment.setPaymentId(subscriptionId);

                try {
                // Recupera i dettagli della sottoscrizione da Stripe
                    Subscription subscription = Subscription.retrieve(subscriptionId);

                // Trova le prenotazioni associate a questo pagamento
                    List<Prenotazione> prenotazioni = pagamentoRepository.findPrenotazioniByPagamentoId(payment.getId());

                // Modifica la sottoscrizione in base alla prima prenotazione (se presente)
                    if (!prenotazioni.isEmpty()) {
                        tweakSubscription(subscription, prenotazioni.getFirst());
                    }

                } catch (StripeException e) {
                throw new RuntimeException("Errore durante il recupero dei dettagli della sottoscrizione", e);
                }
            }

        // Aggiorna lo stato del pagamento a COMPLETATO
            payment.setStatus(PaymentStatus.COMPLETED);

        // Salva il record del pagamento aggiornato
            pagamentoRepository.save(payment);
        } else {
        // Logga un errore se il pagamento non viene trovato
        logger.error("Pagamento non trovato per paymentId: {}", paymentId);
        }
    }

    @Override
    public void successfulRecurringPayment(String paymentId) {
        // Imposta la chiave segreta di Stripe per l'API
        Stripe.apiKey = stripeSecretKey;

        try {
            // Passo 1: Recupera il pagamento e le prenotazioni associate
            Pagamento pagamento = pagamentoRepository.findByPaymentId(paymentId)
                    .orElseThrow(() -> new RuntimeException("Pagamento non trovato per paymentId: " + paymentId));

            // Recupera le prenotazioni associate al pagamento
            List<Prenotazione> prenotazioni = pagamentoRepository.findPrenotazioniByPagamentoId(pagamento.getId());
            if (prenotazioni.isEmpty()) {
                throw new RuntimeException("Nessuna prenotazione trovata per il pagamento: " + pagamento.getId());
            }

            // Prendi la prima prenotazione dalla lista (supponendo che ce ne sia almeno una)
            Prenotazione prenotazione = prenotazioni.getFirst();

            // Passo 2: Crea la ricorrenza e calcola i giorni di posticipo
            int postponeDays = prenotazioneService.createRecurrence(prenotazione);

            // Passo 3: Recupera la sottoscrizione da Stripe utilizzando l'ID del pagamento
            Subscription subscription = Subscription.retrieve(paymentId);

            // Verifica se il posticipo è superiore a 7 giorni
            if (postponeDays > 7) {
                // Passo 4: Se il posticipo è superiore a 7 giorni, rimborsa l'ultima fattura e cancella la sottoscrizione
                refundLastInvoiceAndCancelSubscription(subscription);
            } else {
                // Passo 5: Se il posticipo è inferiore o uguale a 7 giorni, aggiorna l'ancoraggio del ciclo di fatturazione
                // e imposta le proroghe per adattare la sottoscrizione alla nuova data
                updateBillingCycleAnchor(subscription, postponeDays, prenotazione.getCadenza());
                logger.debug("Prenotazione posticipata di {} giorni", postponeDays);
            }
        } catch (StripeException e) {
            // Gestisce gli errori specifici di Stripe
            throw new RuntimeException("Errore durante il pagamento ricorrente: " + e.getMessage(), e);
        }
    }

    private void refundLastInvoiceAndCancelSubscription(Subscription subscription) throws StripeException {
    // Imposta la chiave segreta di Stripe per l'API
        Stripe.apiKey = stripeSecretKey;

    // Passo 1: Recupera tutte le fatture associate alla sottoscrizione
        Map<String, Object> invoiceParams = new HashMap<>();
    invoiceParams.put("subscription", subscription.getId()); // Filtra le fatture per l'ID della sottoscrizione
    InvoiceCollection invoices = Invoice.list(invoiceParams); // Ottieni la lista delle fatture

    // Passo 2: Trova l'ultima fattura con un importo diverso da zero
        Invoice latestNonZeroInvoice = null;
        for (Invoice invoice : invoices.getData()) {
            if (invoice.getAmountDue() > 0) {
            latestNonZeroInvoice = invoice; // Memorizza l'ultima fattura con importo diverso da zero
            break; // Interrompi il ciclo una volta trovata la fattura
            }
        }

    // Se non viene trovata alcuna fattura con importo diverso da zero, lancia un'eccezione
        if (latestNonZeroInvoice == null) {
            throw new RuntimeException("Nessuna invoice con importo diverso da 0 trovata per la subscription: " + subscription.getId());
        }

    // Passo 3: Recupera il payment intent (intento di pagamento) dalla fattura
        String paymentIntentId = latestNonZeroInvoice.getPaymentIntent();

    // Se il payment intent non è presente, lancia un'eccezione
        if (paymentIntentId == null) {
            throw new RuntimeException("Nessun payment intent trovato per l'invoice: " + latestNonZeroInvoice.getId());
        }

    // Passo 4: Crea un rimborso per il payment intent
        RefundCreateParams refundParams = RefundCreateParams.builder()
            .setPaymentIntent(paymentIntentId) // Imposta l'ID del payment intent da rimborsare
                .build();

    // Esegue il rimborso
        Refund.create(refundParams);

    // Passo 5: Cancella la sottoscrizione
    Subscription canceledSubscription = subscription.cancel(); // Cancella la sottoscrizione
    logger.debug("Subscription cancellata: {}", canceledSubscription.getId()); // Logga l'ID della sottoscrizione cancellata
    }

    private void updateBillingCycleAnchor(Subscription subscription, int postponeDays, Cadenza cadenza) throws StripeException {
    // Imposta la chiave segreta di Stripe per l'API
        Stripe.apiKey = stripeSecretKey;

    // Determina il numero di giorni corrispondenti alla cadenza specificata
        int ggCadenza;
        switch (cadenza) {
        case SETTIMANALE -> ggCadenza = 7; // Cadenza settimanale: 7 giorni
        case BISETTIMANALE -> ggCadenza = 14; // Cadenza bisettimanale: 14 giorni
        case MENSILE -> ggCadenza = 30; // Cadenza mensile: 30 giorni (approssimato)
        default -> throw new IllegalArgumentException("Cadenza non supportata: " + cadenza);
        }

    // Calcola la nuova data di fine del periodo di prova:
    // - Parte dalla data corrente (Instant.now())
    // - Aggiunge i giorni di posticipo (postponeDays)
    // - Aggiunge i giorni corrispondenti alla cadenza (ggCadenza)
    // Il risultato è una data che rappresenta 2 giorni prima del prossimo appuntamento.
        Instant newTrialEnd = Instant.now()
            .plus(postponeDays, ChronoUnit.DAYS) // Aggiunge i giorni di posticipo
            .plus(ggCadenza, ChronoUnit.DAYS); // Aggiunge i giorni della cadenza

    // Configura i parametri per aggiornare la sottoscrizione:
    // - Imposta la nuova data di fine del periodo di prova (newTrialEnd)
    // - Disabilita il comportamento di prorata (ProrationBehavior.NONE) per evitare addebiti aggiuntivi
        SubscriptionUpdateParams updateParams = SubscriptionUpdateParams.builder()
            .setTrialEnd(newTrialEnd.getEpochSecond()) // Imposta la nuova data di fine del periodo di prova
            .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.NONE) // Disabilita la prorata
                .build();

    // Aggiorna la sottoscrizione con i nuovi parametri
        Subscription updatedSubscription = subscription.update(updateParams);

    // Logga la nuova data di fine del periodo di prova per tracciare l'aggiornamento
    logger.debug("Nuova data di fine del periodo di prova impostata a: {}", updatedSubscription.getTrialEnd());
    }

    private void tweakSubscription(Subscription subscription, Prenotazione prenotazione) throws StripeException {
        // Imposta la chiave segreta di Stripe per l'API
        Stripe.apiKey = stripeSecretKey;

        // Recupera la data e l'ora della prima prenotazione
        LocalDateTime firstBookingDate = prenotazione.getDataEOra();

        // Determina il numero di giorni corrispondenti alla cadenza della prenotazione
        int cadenceDays = switch (prenotazione.getCadenza()) {
            case Cadenza.SETTIMANALE -> 7; // Cadenza settimanale: 7 giorni
            case Cadenza.BISETTIMANALE -> 14; // Cadenza bisettimanale: 14 giorni
            case Cadenza.MENSILE -> 30; // Cadenza mensile: 30 giorni (approssimato)
            default -> throw new IllegalArgumentException("Tipo di cadenza non valido.");
        };

        // Calcola la data della prossima prenotazione in base alla cadenza
        LocalDateTime nextBookingDate = firstBookingDate.plusDays(cadenceDays);

        // Calcola il numero di giorni tra oggi e la prossima prenotazione
        long daysUntilNextBooking = ChronoUnit.DAYS.between(
                Instant.now().atZone(ZoneOffset.UTC).toLocalDate(),
                nextBookingDate.toLocalDate()
        );

        // Se la prossima prenotazione è entro il periodo della cadenza
        if (daysUntilNextBooking <= cadenceDays) {
            // Utilizza il billing_cycle_anchor per sincronizzare il ciclo di fatturazione
            long billingCycleAnchor = nextBookingDate
                    .minusDays(2) // 2 giorni prima della prossima prenotazione
                    .atZone(ZoneOffset.UTC) // Converte in UTC
                    .toEpochSecond(); // Converte in timestamp Unix (secondi)

            // Configura i parametri per aggiornare la sottoscrizione
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("billing_cycle_anchor", billingCycleAnchor); // Imposta l'ancoraggio del ciclo di fatturazione
            parameters.put("proration_behavior", "none"); // Disabilita la prorata

            // Aggiorna la sottoscrizione con i nuovi parametri
            Subscription updatedSubscription = subscription.update(parameters);
            logger.debug("Sottoscrizione aggiornata con billing_cycle_anchor: {}", updatedSubscription.getBillingCycleAnchor());
        } else {
            // Se la prossima prenotazione è oltre il periodo della cadenza, utilizza un periodo di prova
            long trialEnd = nextBookingDate
                    .minusDays(2) // 2 giorni prima della prossima prenotazione
                    .atZone(ZoneOffset.UTC) // Converte in UTC
                    .toEpochSecond(); // Converte in timestamp Unix (secondi)

            // Configura i parametri per aggiornare la sottoscrizione con un periodo di prova
            SubscriptionUpdateParams updateParams = SubscriptionUpdateParams.builder()
                    .setTrialEnd(trialEnd) // Imposta la fine del periodo di prova
                    .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.NONE) // Disabilita la prorata
                    .build();

            // Aggiorna la sottoscrizione con i nuovi parametri
            Subscription updatedSubscription = subscription.update(updateParams);
            logger.debug("Sottoscrizione aggiornata con trial_end: {}", updatedSubscription.getTrialEnd());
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