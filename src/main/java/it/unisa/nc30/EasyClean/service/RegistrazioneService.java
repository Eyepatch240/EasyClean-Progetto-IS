package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.RegistrazioneRequest;
import it.unisa.nc30.EasyClean.model.Indirizzo;
import it.unisa.nc30.EasyClean.model.Utente;
import org.springframework.transaction.annotation.Transactional;

public interface RegistrazioneService {

    @Transactional
    public void registrazioneUtente(RegistrazioneRequest request);

    public Utente mapToUtente(RegistrazioneRequest request);

    public Indirizzo mapToIndirizzo(RegistrazioneRequest request);
}
