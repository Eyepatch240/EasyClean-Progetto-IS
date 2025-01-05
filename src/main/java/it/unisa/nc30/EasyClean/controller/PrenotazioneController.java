package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.model.Prenotazione;
import it.unisa.nc30.EasyClean.service.PrenotazioneService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
public class PrenotazioneController {

    //TODO: capire se impedire all'utente che non potrebbe avere accesso a quella prenotazione, in quel caso tocca fare un altro service che usa questo service e scarporare un minimo di cose
    private final PrenotazioneService prenotazioneService;

    /**
     * Crea una nuova prenotazione.
     *
     * @param prenotazioneRequest l'oggetto contenente i dettagli della prenotazione da creare
     * @return una risposta HTTP 200 OK se la prenotazione è stata creata con successo
     */
    @PostMapping("/prenotazione")
    public ResponseEntity<Void> creaPrenotazione(@RequestBody PrenotazioneRequest prenotazioneRequest) {
        prenotazioneService.creazionePrenotazione(prenotazioneRequest);
        return ResponseEntity.ok().build();
    }

    /**
     * Visualizza tutte le prenotazioni dell'utente autenticato.
     *
     * @return una lista di oggetti PrenotazioneRequest contenenti i dettagli delle prenotazioni dell'utente
     */
    @GetMapping("/prenotazione")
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
    @GetMapping("/prenotazione/{id}")
    public ResponseEntity<Prenotazione> visualizzaDatiPrenotazione(@PathVariable Long id) {
        Prenotazione prenotazione = prenotazioneService.getPrenotazione(id);
        return ResponseEntity.ok(prenotazione);
    }

    /**
     * Modifica una prenotazione esistente.
     *
     * @param id l'ID della prenotazione da modificare
     * @param prenotazioneRequest l'oggetto contenente i nuovi dettagli della prenotazione
     * @return una risposta HTTP 204 No Content se la prenotazione è stata aggiornata con successo
     */
    @PutMapping("/prenotazione/{id}")
    public ResponseEntity<Void> modificaPrenotazione(@PathVariable Long id, @RequestBody PrenotazioneRequest prenotazioneRequest) {
        prenotazioneService.updatePrenotazione(id, prenotazioneRequest);
        return ResponseEntity.noContent().build();
    }

    /**
     * Annulla una prenotazione specifica.
     *
     * @param id l'ID della prenotazione da annullare
     * @return una risposta HTTP 204 No Content se la prenotazione è stata eliminata con successo
     */
    @DeleteMapping("/prenotazione/{id}")
    public ResponseEntity<Void> annullaPrenotazione(@PathVariable Long id) {
        prenotazioneService.deletePrenotazione(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Visualizza tutte le prenotazioni (solo per amministratori).
     *
     * @return una lista di oggetti PrenotazioneRequest contenenti i dettagli di tutte le prenotazioni
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/prenotazione/all")
    public ResponseEntity<List<PrenotazioneRequest>> visualizzaPrenotazioni() {
        List<Prenotazione> prenotazioni = prenotazioneService.getAllPrenotazioni();
        return ResponseEntity.ok(prenotazioneService.mapToPrenotazioneRequest(prenotazioni));
    }
}