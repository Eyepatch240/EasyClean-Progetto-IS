package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.RegistrazioneRequest;
import it.unisa.nc30.EasyClean.service.RegistrazioneServiceImpl;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/signup")
public class RegistrazioneController {

    private final RegistrazioneServiceImpl service;

    public RegistrazioneController(RegistrazioneServiceImpl service) {
        this.service = service;
    }

    @PostMapping
    public void registrazione(@Valid @RequestBody RegistrazioneRequest request) {
        service.registrazioneUtente(request);
    }

}
