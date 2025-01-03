package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.RegistrazioneRequest;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.exception.UserAlreadyRegisteredException;
import it.unisa.nc30.EasyClean.model.Indirizzo;
import it.unisa.nc30.EasyClean.model.Utente;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementazione del servizio di registrazione utente.
 * Gestisce la registrazione di un nuovo utente nel sistema.
 */
@Service
public class RegistrazioneServiceImpl implements RegistrazioneService {

    private final UtenteServiceImpl utenteService;

    private final IndirizzoServiceImpl indirizzoService;

    private final PasswordEncoder encoder;

    /**
     * Costruttore per l'iniezione delle dipendenze.
     *
     * @param utenteService Servizio per la gestione degli utenti.
     * @param indirizzoService Servizio per la gestione degli indirizzi.
     * @param encoder Codificatore per le password.
     */
    public RegistrazioneServiceImpl(UtenteServiceImpl utenteService, IndirizzoServiceImpl indirizzoService,
                                    PasswordEncoder encoder) {
        this.utenteService = utenteService;
        this.indirizzoService = indirizzoService;
        this.encoder = encoder;
    }

    /**
     * Registra un nuovo utente nel sistema.
     * Verifica che le password coincidano e che l'email non sia già registrata.
     * Crea un nuovo indirizzo e un nuovo utente associato.
     *
     * @param request DTO contenente i dati di registrazione.
     * @throws PasswordMismatchException Se le password non coincidono.
     * @throws UserAlreadyRegisteredException Se l'email è già registrata.
     */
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

    /**
     * Mappa i dati della richiesta di registrazione in un oggetto Utente.
     *
     * @param request DTO contenente i dati di registrazione.
     * @return Oggetto Utente mappato.
     */
    private Utente mapToUtente(RegistrazioneRequest request) {

        Utente utente = new Utente();
        utente.setNome(request.getNome());
        utente.setCognome(request.getCognome());
        utente.setCellulare(request.getCellulare());
        utente.setEmail(request.getEmail());
        String password = encoder.encode(request.getPassword());
        utente.setPassword(password);

        return utente;

    }

    /**
     * Mappa i dati della richiesta di registrazione in un oggetto Indirizzo.
     *
     * @param request DTO contenente i dati di registrazione.
     * @return Oggetto Indirizzo mappato.
     */
    private Indirizzo mapToIndirizzo(RegistrazioneRequest request) {

        Indirizzo indirizzo = new Indirizzo();
        indirizzo.setProvincia(request.getProvincia());
        indirizzo.setCitta(request.getCitta());
        indirizzo.setVia(request.getVia());

        return indirizzo;
    }

}
