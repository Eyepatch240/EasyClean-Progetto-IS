package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.model.Indirizzo;
import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Implementazione del servizio di autenticazione.
 * Gestisce l'autenticazione degli utenti, la generazione di token JWT e la gestione dei dati degli utenti.
 */
@Service
public class AutenticazioneServiceImpl implements AutenticazioneService {

    // Tempo di scadenza del token JWT, configurato tramite properties
    @Value("${jwt.expiration-time}")
    private long expirationTime;

    // Gestore dell'autenticazione, iniettato tramite costruttore
    private final AuthenticationManager authManager;
    // Servizio per la generazione e gestione dei token JWT
    private final JWTServiceImpl jwtService;

    // Codificatore di password per la gestione sicura delle credenziali
    private final PasswordEncoder encoder;

    // Logger per tracciare le operazioni e gli errori
    private static final Logger logger = LoggerFactory.getLogger(AutenticazioneServiceImpl.class);

    // Servizio per la gestione degli utenti nel database
    private final UtenteService utenteService;

    /**
     * Costruttore per l'iniezione delle dipendenze.
     *
     * @param authManager Gestore dell'autenticazione.
     * @param jwtService Servizio per la generazione di token JWT.
     * @param encoder Codificatore di password.
     * @param utenteService Servizio per la gestione degli utenti.
     */
    public AutenticazioneServiceImpl(AuthenticationManager authManager, JWTServiceImpl jwtService, PasswordEncoder encoder,
                                     UtenteService utenteService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.encoder = encoder;
        this.utenteService = utenteService;
    }

    /**
     * Verifica le credenziali dell'utente.
     *
     * @param request Oggetto contenente le credenziali (email e password).
     * @return true se l'autenticazione ha successo, false altrimenti.
     */
    @Override
    public boolean verify(AccessoRequest request) {
        try {
            // Autentica l'utente utilizzando l'email e la password fornite
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            logger.info("Autenticazione riuscita per l'utente: {}", request.getEmail());
            return true;
        } catch (AuthenticationException e) {
            // Log dell'errore in caso di fallimento dell'autenticazione
            logger.error("Autenticazione fallita per l'utente: {}", request.getEmail(), e);
            return false;
        }
    }

    /**
     * Aggiunge un token JWT come cookie alla risposta HTTP.
     *
     * @param accessoRequest Oggetto contenente le credenziali dell'utente.
     * @param response Risposta HTTP a cui aggiungere il cookie.
     */
    @Override
    public void attachToken(AccessoRequest accessoRequest, HttpServletResponse response) {
        // Recupera l'utente dal database utilizzando l'email
        Utente utente = utenteService.getUtenteByEmail(accessoRequest.getEmail()).orElseThrow();
        
        // Genera un token JWT per l'utente
        String jwtToken = jwtService.generateToken(utente);

        // Costruisce l'header del cookie con opzioni di sicurezza
        String cookieHeader = String.format(
                "jwtToken=%s; Path=/; SameSite=Strict; Max-Age=%d",
                jwtToken,
                expirationTime
        );

        // Aggiunge l'header del cookie alla risposta HTTP
        response.addHeader("Set-Cookie", cookieHeader);
    }

    /**
     * Effettua il logout rimuovendo il cookie JWT dalla risposta HTTP.
     *
     * @param response Risposta HTTP da cui rimuovere il cookie.
     */
    @Override
    public void logout(HttpServletResponse response) {
        // Crea un cookie con lo stesso nome ma con valore nullo e scadenza immediata
        Cookie cookie = new Cookie("jwtToken", null);
        cookie.setMaxAge(0); // Imposta il cookie come scaduto
        cookie.setPath("/");
        response.addCookie(cookie);

        // Cancella il contesto di sicurezza
        SecurityContextHolder.clearContext();
    }

    /**
     * Recupera il profilo dell'utente attualmente autenticato.
     *
     * @return Un oggetto UtenteProfileDTO contenente i dettagli del profilo dell'utente.
     */
    @Override
    public UtenteProfileDTO getUser() {
        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene lo userPrincipal dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Mappa l'utente a un DTO di profilo e lo ritorna
        return mapToUtenteProfileDTO(userPrincipal.getUtente());
    }

    /**
     * Recupera il profilo di un utente specifico tramite ID.
     *
     * @param id L'ID dell'utente da recuperare.
     * @return Un oggetto UtenteProfileDTO contenente i dettagli del profilo dell'utente.
     */
    @Override
    public UtenteProfileDTO getUser(long id) throws EntityNotFoundException {
        // Recupera l'utente dal database e lo mappa a un DTO di profilo
        return mapToUtenteProfileDTO(utenteService.getUtenteById(id));
    }

    /**
     * Aggiorna i dati dell'utente attualmente autenticato.
     *
     * @param request Oggetto contenente i nuovi dati da aggiornare.
     */
    @Override
    public void updateUser(UtenteFormRequest request) {
        // Esegue un controllo preliminare sui dati della richiesta
        briefUpdateCheck(request);

        // Mappa i dati della richiesta in un oggetto Utente
        Utente utente = mapToUtente(request);

        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene l'utente principale dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Imposta l'ID dell'oggetto utente con quello dell'utente autenticato
        utente.setId(userPrincipal.getUserID());

        // Aggiorna l'utente nel database
        utenteService.updateUtente(utente);
    }

    /**
     * Aggiorna i dati di un utente specifico tramite ID.
     *
     * @param request Oggetto contenente i nuovi dati da aggiornare.
     * @param id L'ID dell'utente da aggiornare.
     */
    @Override
    public void updateUser(UtenteFormRequest request, long id) {
        // Esegue un controllo preliminare sui dati della richiesta
        briefUpdateCheck(request);

        // Mappa i dati della richiesta in un oggetto Utente
        Utente utente = mapToUtente(request);

        // Imposta l'ID dell'utente con quello fornito
        utente.setId(id);

        // Aggiorna l'utente nel database
        utenteService.updateUtente(utente);
    }

    /**
     * Esegue un controllo preliminare sui dati della richiesta di aggiornamento.
     *
     * @param request Oggetto contenente i dati da aggiornare.
     */
    private void briefUpdateCheck(UtenteFormRequest request) {
        if(request.getEmail() != null) {
            throw new IllegalArgumentException("L'email non puo' essere modificata.");
    }
        // Verifica che le password coincidano, se presenti
        if (!(request.getPassword() == null || request.getPassword().isBlank())) {
            if (!request.getPassword().equals(request.getRepeatPassword())) {
                throw new PasswordMismatchException("Password e ripeti password devono essere uguali.");
            }
        }
    }

    /**
     * Elimina l'utente attualmente autenticato.
     */
    @Override
    public void deleteUser() {
        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene l'utente principale dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Elimina l'utente dal database
        utenteService.deleteUtente(userPrincipal.getUserID());
    }

    /**
     * Elimina un utente specifico tramite ID.
     *
     * @param id L'ID dell'utente da eliminare.
     */
    @Override
    public void deleteUser(long id) throws EntityNotFoundException {
        // Elimina l'utente dal database
        utenteService.deleteUtente(id);
    }

    /**
     * Recupera una lista di riepiloghi di tutti gli utenti.
     *
     * @return Una lista di oggetti UtenteSummaryDTO contenenti i riepiloghi degli utenti.
     */
    @Override
    public List<UtenteSummaryDTO> getAllUserSummaries() {
        // Recupera tutti i riepiloghi degli utenti dal database
        return utenteService.getAllUtenteSummaries();
    }

    /**
     * Mappa un oggetto Utente a un oggetto UtenteProfileDTO.
     *
     * @param utente L'oggetto Utente da mappare.
     * @return Un oggetto UtenteProfileDTO contenente i dettagli del profilo dell'utente.
     */
    private UtenteProfileDTO mapToUtenteProfileDTO(Utente utente) {
        return new UtenteProfileDTO(
                utente.getEmail(),
                utente.getNome(),
                utente.getCognome(),
                utente.getIndirizzo(),
                utente.getCellulare()
        );
    }

    /**
     * Mappa i dati della richiesta di aggiornamento in un oggetto Utente.
     *
     * @param request DTO contenente i dati da aggiornare.
     * @return Oggetto Utente mappato.
     */
    private Utente mapToUtente(UtenteFormRequest request) {
        Utente utente = new Utente();

        utente.setNome(request.getNome());
        utente.setCognome(request.getCognome());
        utente.setCellulare(request.getCellulare());

        // Mappa l'indirizzo se fornito
        if (request.getProvincia() != null || request.getCitta() != null || request.getVia() != null) {
            utente.setIndirizzo(mapToIndirizzo(request));
        }
        // Codifica e imposta la password se fornita
        if (StringUtils.hasText(request.getPassword())) {
            String password = encoder.encode(request.getPassword());
            utente.setPassword(password);
        }

        return utente;
    }

    /**
     * Mappa i dati della richiesta di aggiornamento in un oggetto Indirizzo.
     *
     * @param request DTO contenente i dati da aggiornare.
     * @return Oggetto Indirizzo mappato.
     */
    private Indirizzo mapToIndirizzo(UtenteFormRequest request) {
        Indirizzo indirizzo = new Indirizzo();

        indirizzo.setProvincia(request.getProvincia());
        indirizzo.setCitta(request.getCitta());
        indirizzo.setVia(request.getVia());

        return indirizzo;
    }
}
