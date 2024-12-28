package it.unisa.nc30.EasyClean.controller;

import com.azure.core.annotation.Post;
import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.service.RegistrazioneService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/signup")
public class RegistrazioneController {

    private final RegistrazioneService service;

    public RegistrazioneController(RegistrazioneService service) {
        this.service = service;
    }
}
