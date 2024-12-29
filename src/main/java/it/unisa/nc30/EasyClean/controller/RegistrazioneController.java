package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.RegistrazioneRequest;
import it.unisa.nc30.EasyClean.service.RegistrazioneServiceImpl;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping("/signup")
public class RegistrazioneController {

    private final RegistrazioneServiceImpl service;

    @PostMapping
    public ResponseEntity<String> registrazione(@Valid @RequestBody RegistrazioneRequest request) {
        service.registrazioneUtente(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Utente registrato con successo");
    }

}
