package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.model.Pagamento;
import it.unisa.nc30.EasyClean.model.Prenotazione;

import java.util.List;
import java.util.Optional;

public interface PaymentAdapter {

    /**
     * Crea un pagamento una tantum per una prenotazione.
     *
     * @param prenotazione la prenotazione per cui creare il pagamento
     * @return la risposta del pagamento
     * @throws PaymentException se si verifica un errore durante la creazione del pagamento
     */
    PaymentResponse createOneTimePayment(Prenotazione prenotazione) throws PaymentException;

    /**
     * Crea un abbonamento per una prenotazione.
     *
     * @param prenotazione la prenotazione per cui creare l'abbonamento
     * @return la risposta del pagamento
     * @throws PaymentException se si verifica un errore durante la creazione dell'abbonamento
     */
    PaymentResponse createSubscription(Prenotazione prenotazione) throws PaymentException;

    /**
     * Effettua un rimborso per un pagamento.
     *
     * @param pagamento il pagamento da rimborsare
     * @return la risposta del pagamento
     * @throws PaymentException se si verifica un errore durante il rimborso
     */
    PaymentResponse refundPayment(Pagamento pagamento) throws PaymentException;

    /**
     * Recupera un pagamento in base al suo ID.
     *
     * @param id l'ID del pagamento da recuperare
     * @return il pagamento recuperato
     * @throws PaymentException se si verifica un errore durante il recupero del pagamento
     */
    Pagamento getPagamento(Long id) throws PaymentException;

    /**
     * Recupera un pagamento in base all'ID della prenotazione.
     *
     * @param id l'ID della prenotazione
     * @return il pagamento associato alla prenotazione
     */
    Pagamento getByPrenotazioneId(long id);

    void deletePaymentAndBooking(String paymentId);

    void successfulPayment(String paymentId);
    /**
     * Elimina il pagamento e la prenotazione associati a una sessione.
     *
     * @param sessionId l'ID della sessione
     */
    static void deletePaymentAndBooking(String sessionId) {
    }

    void successfulRecurringPayment(String paymentId);
    /**
     * Gestisce il pagamento avvenuto con successo per una sessione.
     *
     * @param sessionId l'ID della sessione
     */
    static void successfulPayment(String sessionId) {
    }

    List<Prenotazione> getByPagamento_id(long id);

    Optional<Pagamento> findByPaymentId(String sessionId);
}