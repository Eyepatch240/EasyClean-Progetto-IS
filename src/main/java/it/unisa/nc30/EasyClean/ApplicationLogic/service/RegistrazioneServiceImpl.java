package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.exception.UserAlreadyRegisteredException;
import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Implementazione del servizio di registrazione utente.
 * Gestisce la registrazione di un nuovo utente nel sistema.
 */
@Service
public class RegistrazioneServiceImpl implements RegistrazioneService {

    private final UtenteService utenteService;

    private final IndirizzoService indirizzoService;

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
    public void registrazioneUtente(UtenteFormRequest request) {

        validateRequest(request);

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
    private Utente mapToUtente(UtenteFormRequest request) {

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
    private Indirizzo mapToIndirizzo(UtenteFormRequest request) {

        Indirizzo indirizzo = new Indirizzo();
        indirizzo.setProvincia(request.getProvincia());
        indirizzo.setCitta(request.getCitta());
        indirizzo.setVia(request.getVia());

        return indirizzo;
    }

    /**
     * Valida la richiesta di registrazione per assicurarsi che tutti i campi obbligatori siano presenti e non vuoti.
     *
     * @param request DTO contenente i dati di registrazione.
     * @throws IllegalArgumentException Se un campo obbligatorio è vuoto o nullo.
     */
    private void validateRequest(UtenteFormRequest request) {
        if (!StringUtils.hasText(request.getNome())) {
            throw new IllegalArgumentException("Il nome è obbligatorio");
        }
        if (!StringUtils.hasText(request.getCognome())) {
            throw new IllegalArgumentException("Il cognome è obbligatorio");
        }
        if (!StringUtils.hasText(request.getEmail())) {
            throw new IllegalArgumentException("L'email è obbligatoria");
        }
        if (!StringUtils.hasText(request.getPassword())) {
            throw new IllegalArgumentException("La password è obbligatoria");
        }
        if (!StringUtils.hasText(request.getRepeatPassword())) {
            throw new IllegalArgumentException("La ripetizione della password è obbligatoria");
        }
        if (request.getProvincia() == null) {
            throw new IllegalArgumentException("La provincia è obbligatoria");
        }
        if ((StringUtils.hasText(request.getCitta()) && !StringUtils.hasText(request.getVia())) ||
            (!StringUtils.hasText(request.getCitta()) && StringUtils.hasText(request.getVia()))) {
            throw new IllegalArgumentException("Se viene inserita la città, deve essere inserita anche la via, e viceversa.");
        }
    }
}
