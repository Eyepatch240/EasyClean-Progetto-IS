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

    private final PrenotazioneService prenotazioneService;

    @PostMapping("/prenotazione")
    public ResponseEntity<Void> creaPrenotazione(@RequestBody PrenotazioneRequest prenotazioneRequest) {

        prenotazioneService.creazionePrenotazione(prenotazioneRequest);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/prenotazione")
    public ResponseEntity<List<PrenotazioneRequest>> visualizzaPrenotazioniUtente() {
        List<PrenotazioneRequest> prenotazioni = prenotazioneService.getAllPrenotazioniByUser();

        return ResponseEntity.ok((prenotazioni));
    }

    @GetMapping("/prenotazione/{id}")
    public ResponseEntity<Prenotazione> visualizzaDatiPrenotazione(@PathVariable Long id) {
        Prenotazione prenotazione = prenotazioneService.getPrenotazione(id);
        return ResponseEntity.ok(prenotazione);
    }

    @PutMapping("/prenotazione/{id}")
    public ResponseEntity<Void> modificaPrenotazione(@PathVariable Long id, @RequestBody PrenotazioneRequest prenotazioneRequest) {
        prenotazioneService.updatePrenotazione(id, prenotazioneRequest);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/prenotazione/{id}")
    public ResponseEntity<Void> annullaPrenotazione(@PathVariable Long id) {
        prenotazioneService.deletePrenotazione(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/prenotazione/all")
    public ResponseEntity<List<PrenotazioneRequest>> visualizzaPrenotazioni() {
        List<Prenotazione> prenotazioni = prenotazioneService.getAllPrenotazioni();
        return ResponseEntity.ok(prenotazioneService.mapToPrenotazioneRequest(prenotazioni));
    }


}
