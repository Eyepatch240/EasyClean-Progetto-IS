package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.StorageLogic.model.Pagamento;
import it.unisa.nc30.EasyClean.StorageLogic.model.Prenotazione;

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
     * Recupera un pagamento in base all'ID della prenotazione associata.
     *
     * @param id l'ID della prenotazione associata al pagamento
     * @return il pagamento associato alla prenotazione
     */
    Pagamento getByPrenotazioneId(long id);

    /**
     * Elimina un pagamento e la prenotazione associata in base all'ID del pagamento.
     *
     * @param paymentId l'ID del pagamento da eliminare
     */
    void deletePaymentAndBooking(String paymentId);

    /**
     * Gestisce il completamento di un pagamento una tantum.
     *
     * @param paymentId l'ID del pagamento completato
     */
    void successfulPayment(String paymentId);

    /**
     * Gestisce il completamento di un pagamento ricorrente.
     *
     * @param paymentId l'ID del pagamento ricorrente completato
     */
    void successfulRecurringPayment(String paymentId);

    /**
     * Recupera una lista di prenotazioni associate a un pagamento specifico.
     *
     * @param id l'ID del pagamento
     * @return una lista di prenotazioni associate al pagamento
     */
    List<Prenotazione> getByPagamento_id(long id);

    /**
     * Recupera un pagamento in base all'ID della sessione di pagamento.
     *
     * @param sessionId l'ID della sessione di pagamento
     * @return un Optional contenente il pagamento trovato, se presente
     */
    Optional<Pagamento> findByPaymentId(String sessionId);
}