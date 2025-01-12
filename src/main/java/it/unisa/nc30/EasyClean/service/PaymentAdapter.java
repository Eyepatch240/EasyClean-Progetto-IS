package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.model.Pagamento;
import it.unisa.nc30.EasyClean.model.Prenotazione;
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

    Pagamento getByPrenotazioneId(long id);

    static void deletePaymentAndBooking(String sessionId) {
    }

    static void successfulPayment(String sessionId) {
    }

}