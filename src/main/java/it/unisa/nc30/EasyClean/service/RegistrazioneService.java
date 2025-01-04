package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
import org.springframework.transaction.annotation.Transactional;

public interface RegistrazioneService {

    @Transactional
    public void registrazioneUtente(UtenteFormRequest request);

}
