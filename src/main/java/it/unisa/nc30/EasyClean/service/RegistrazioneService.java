package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.RegistrazioneRequest;
import org.springframework.transaction.annotation.Transactional;

public interface RegistrazioneService {

    @Transactional
    public void registrazioneUtente(RegistrazioneRequest request);

}
