package it.unisa.nc30.EasyClean.service;

import org.springframework.stereotype.Service;

@Service
public class RegistrazioneService {

    private final UtenteService utenteService;
    private final IndirizzoService indirizzoService;

    public RegistrazioneService(UtenteService utenteService, IndirizzoService indirizzoService) {
        this.utenteService = utenteService;
        this.indirizzoService = indirizzoService;
    }

}
