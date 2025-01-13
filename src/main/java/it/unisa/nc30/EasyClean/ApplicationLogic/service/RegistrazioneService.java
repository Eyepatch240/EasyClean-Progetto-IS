package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import org.springframework.transaction.annotation.Transactional;

public interface RegistrazioneService {

    @Transactional
    void registrazioneUtente(UtenteFormRequest request);

}
