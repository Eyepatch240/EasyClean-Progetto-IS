package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.service.AutenticazioneServiceImpl;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
public class AutenticazioneController {

    private final AutenticazioneServiceImpl service;

    @PostMapping("/login")
    public String accesso(@Valid @RequestBody AccessoRequest request){
        return service.verify(request);
    }


}
