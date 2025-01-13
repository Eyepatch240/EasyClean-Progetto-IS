package it.unisa.nc30.EasyClean.ApplicationLogic.controller;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.StorageLogic.model.Cadenza;
import it.unisa.nc30.EasyClean.StorageLogic.model.Pagamento;
import it.unisa.nc30.EasyClean.StorageLogic.model.Prenotazione;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.PaymentAdapter;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.PrenotazioneService;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("/prenotazione")

public class PrenotazioneController {

    //TODO: capire se impedire all'utente che non potrebbe avere accesso a quella prenotazione,
    // in quel caso tocca fare un altro service che usa questo service e scarporare un minimo di cose
    private final PrenotazioneService prenotazioneService;
    private final PaymentAdapter paymentAdapter;
    /**
     * Crea una nuova prenotazione.
     *
     * @param prenotazioneRequest l'oggetto contenente i dettagli della prenotazione da creare
     * @return una risposta HTTP 200 OK se la prenotazione e il link al pagamanto sono stati creati con successo
     */
    @PostMapping
    public ResponseEntity<?> creaPrenotazione(@RequestBody PrenotazioneRequest prenotazioneRequest) {
        try {
            // Step 1: Creo la prenotazione
            Prenotazione prenotazione = prenotazioneService.creazionePrenotazione(prenotazioneRequest);
            PaymentResponse paymentResponse;

            // Step 2: Gestisco in base alla cadenza
            if (prenotazione.getCadenza() == Cadenza.UNA_TANTUM) {
                try {
                    paymentResponse = paymentAdapter.createOneTimePayment(prenotazione);
                } catch (PaymentException e) {
                    // Cancello la prenotazione se si e' verificato un errore nella creazione del pagamento
                    prenotazioneService.deletePrenotazione(prenotazione.getId());
                    return ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Failed to create one-time payment: " + e.getMessage());
                }
            } else {
                try {
                    paymentResponse = paymentAdapter.createSubscription(prenotazione);
                } catch (PaymentException e) {
                    // Cancello la prenotazione se si e' verificato un errore nella creazione del pagamento
                    prenotazioneService.deletePrenotazione(prenotazione.getId());
                    return ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Failed to create subscription: " + e.getMessage());
                }
            }

            // Step 3: Ritorno la response con status 200
            return ResponseEntity.ok(paymentResponse);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }

    /**
     * Visualizza tutte le prenotazioni dell'utente autenticato.
     *
     * @return una lista di oggetti PrenotazioneRequest contenenti i dettagli delle prenotazioni dell'utente
     */
    @GetMapping
    public ResponseEntity<List<PrenotazioneRequest>> visualizzaPrenotazioniUtente() {
        List<PrenotazioneRequest> prenotazioni = prenotazioneService.getAllPrenotazioniByUser();
        return ResponseEntity.ok((prenotazioni));
    }

    /**
     * Visualizza i dettagli di una prenotazione specifica.
     *
     * @param id l'ID della prenotazione da visualizzare
     * @return l'oggetto Prenotazione corrispondente all'ID fornito
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> visualizzaDatiPrenotazione(@PathVariable Long id) {
        try {
            Prenotazione prenotazione = prenotazioneService.getPrenotazione(id);
            return ResponseEntity.ok(prenotazione);
        } catch (Exception e) {
            return ResponseEntity
                    .status(500)
                    .body(e.getMessage());
        }
    }

    /**
     * Modifica una prenotazione esistente.
     *
     * @param id                  l'ID della prenotazione da modificare
     * @param prenotazioneRequest l'oggetto contenente i nuovi dettagli della prenotazione
     * @return una risposta HTTP 204 No Content se la prenotazione è stata aggiornata con successo
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> modificaPrenotazione(@PathVariable Long id, @RequestBody PrenotazioneRequest prenotazioneRequest) {

        try {
            prenotazioneService.updatePrenotazione(id, prenotazioneRequest);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity
                    .status(500)
                    .body(e.getMessage());
        }

    }

    /**
     * Annulla una prenotazione specifica.
     *
     * @param id l'ID della prenotazione da annullare
     * @return una risposta HTTP 204 No Content se la prenotazione è stata eliminata con successo
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> annullaPrenotazione(@PathVariable Long id) {
        try {
            // Step 1: Cancel the Prenotazione
            prenotazioneService.cancelPrenotazione(id);

            // Step 2: Retrieve the Pagamento
            Pagamento pagamento = paymentAdapter.getByPrenotazioneId(id);

            // Step 3: Refund the payment
            paymentAdapter.refundPayment(pagamento);

            return ResponseEntity.ok().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (PaymentException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Errore imprevisto: " + e.getMessage());
        }
    }

    /**
     * Visualizza tutte le prenotazioni (solo per amministratori).
     *
     * @return una lista di oggetti PrenotazioneRequest contenenti i dettagli di tutte le prenotazioni
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<PrenotazioneRequest>> visualizzaPrenotazioni() {
        List<PrenotazioneRequest> prenotazioni = prenotazioneService.getAllPrenotazioni();
        return ResponseEntity.ok(prenotazioni);
    }

    /**
     * Restituisce gli slot orari disponibili, in base alla provincia, data e durata inserite.
     *
     * @param payload
     * @return una lista di valori bool in base alla disponibilita' dello slot.
     */
    @PostMapping("/getSlots")
    public ResponseEntity<List<Boolean>> visualizzaSlots(@RequestBody Map<String, Object> payload) {
        String provincia = (String) payload.get("provincia");
        LocalDateTime dataEOra = LocalDateTime.parse((String) payload.get("dataEOra"));
        int durata = (int) payload.get("durata");
        List<Boolean> slotDisponibili = prenotazioneService.getAvailableDates(provincia, dataEOra, durata);
        return ResponseEntity.ok(slotDisponibili);
    }
}