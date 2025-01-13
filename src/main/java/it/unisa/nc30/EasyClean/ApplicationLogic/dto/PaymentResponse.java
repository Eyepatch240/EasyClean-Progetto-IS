package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Classe DTO (Data Transfer Object) che rappresenta la risposta di un pagamento.
 * Contiene informazioni relative all'identificativo del pagamento, lo stato, un messaggio descrittivo,
 * l'identificativo della sessione e l'URL per il completamento del pagamento.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {
    /**
     * Identificativo univoco della transazione di pagamento.
     */
    private String paymentId;

    /**
     * Stato corrente della transazione di pagamento.
     * I valori possibili possono essere "SUCCESS", "FAILED", "PENDING", ecc.
     */
    private String status;

    /**
     * Messaggio che fornisce informazioni aggiuntive sullo stato del pagamento.
     * Può contenere un messaggio di errore o una conferma di successo.
     */
    private String message;

    /**
     * Identificativo della sessione associata alla transazione di pagamento.
     * Utilizzato tipicamente per identificare la sessione in cui è stato avviato il pagamento.
     */
    private String sessionId;

    /**
     * URL dove l'utente può completare il processo di pagamento.
     * Utilizzato tipicamente per reindirizzare l'utente a un gateway di pagamento.
     */
    private String checkoutUrl;

}
