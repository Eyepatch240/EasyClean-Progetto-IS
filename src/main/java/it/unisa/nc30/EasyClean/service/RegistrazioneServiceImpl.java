package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.RegistrazioneRequest;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.exception.UserAlreadyRegisteredException;
import it.unisa.nc30.EasyClean.model.Indirizzo;
import it.unisa.nc30.EasyClean.model.Utente;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrazioneServiceImpl implements RegistrazioneService {

    private final UtenteServiceImpl utenteService;

    private final IndirizzoServiceImpl indirizzoService;

    private final PasswordEncoder encoder;

    public RegistrazioneServiceImpl(UtenteServiceImpl utenteService, IndirizzoServiceImpl indirizzoService,
                                    PasswordEncoder encoder) {
        this.utenteService = utenteService;
        this.indirizzoService = indirizzoService;
        this.encoder = encoder;
    }

    @Transactional
    public void registrazioneUtente(RegistrazioneRequest request) {

        if(!request.getPassword().equals(request.getRepeatPassword())) {
            throw new PasswordMismatchException();
        }

        if(utenteService.getUtenteByEmail(request.getEmail()).isPresent()) {
            throw new UserAlreadyRegisteredException();
        }

        Indirizzo indirizzo = mapToIndirizzo(request);
        indirizzoService.createIndirizzo(indirizzo);

        Utente utente = mapToUtente(request);
        utente.setIndirizzo(indirizzo);
        utenteService.createUtente(utente);

    }

    public Utente mapToUtente(RegistrazioneRequest request) {

        Utente utente = new Utente();
        utente.setNome(request.getNome());
        utente.setCognome(request.getCognome());
        utente.setEmail(request.getEmail());
        String password = encoder.encode(request.getPassword());
        utente.setPassword(password);

        return utente;

    }

    public Indirizzo mapToIndirizzo(RegistrazioneRequest request) {

        Indirizzo indirizzo = new Indirizzo();
        indirizzo.setProvincia(request.getProvincia());
        indirizzo.setCitta(request.getCitta());
        indirizzo.setVia(request.getVia());

        return indirizzo;
    }

}
