package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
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
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

/**
 * Implementazione del servizio di autenticazione.
 * Gestisce l'autenticazione degli utenti, e la gestione dei dati degli stessi.
 */
@Service
public class AutenticazioneServiceImpl implements AutenticazioneService {

    @Value("${jwt.expiration-time}")
    private long expirationTime;

    private final AuthenticationManager authManager; // Gestore dell'autenticazione
    private final JWTServiceImpl jwtService; // Servizio per la generazione di token JWT
    private static final Logger logger = LoggerFactory.getLogger(AutenticazioneServiceImpl.class);
    private final UtenteService utenteService; // Servizio per la gestione degli utenti

    /**
     * Costruttore per dependency injection.
     *
     * @param authManager   Gestore dell'autenticazione.
     * @param jwtService    Servizio per la generazione di token JWT.
     * @param utenteService Servizio per la gestione degli utenti.
     */
    public AutenticazioneServiceImpl(AuthenticationManager authManager, JWTServiceImpl jwtService, UtenteService utenteService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.utenteService = utenteService;
    }

    /**
     * Verifica le credenziali dell'utente.
     *
     * @param request Oggetto contenente le credenziali dell'utente.
     * @return true se l'autenticazione ha successo, false altrimenti.
     */
    public boolean verify(AccessoRequest request) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            logger.info("Autenticazione riuscita per l'utente: {}", request.getEmail());
            return true;
        } catch (AuthenticationException e) {
            return false;
        }
    }

    /**
     * Aggiunge un token JWT come cookie alla risposta HTTP.
     *
     * @param accessoRequest Oggetto contenente le credenziali dell'utente.
     * @param response       Risposta HTTP a cui aggiungere il cookie.
     */
    public void attachToken(AccessoRequest accessoRequest, HttpServletResponse response) {
        // Genera il token JWT
        Utente utente = utenteService.getUtenteByEmail(accessoRequest.getEmail()).orElseThrow();
        String jwtToken = jwtService.generateToken(utente);

        // Costruisce l'header del cookie con opzioni di sicurezza
        String cookieHeader = String.format(
                "jwtToken=%s; Path=/; SameSite=Strict; Max-Age=%d",
                jwtToken,
                expirationTime
        );

        // Aggiunge l'header del cookie alla risposta
        response.addHeader("Set-Cookie", cookieHeader);
    }

    /**
     * Effettua il logout rimuovendo il cookie JWT dalla risposta HTTP.
     *
     * @param response Risposta HTTP da cui rimuovere il cookie.
     */
    public void logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwtToken", null);
        cookie.setMaxAge(0); // Imposta il cookie come scaduto
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    /**
     * Recupera i dati di un utente specifico.
     *
     * @param id ID dell'utente da recuperare.
     * @return L'utente corrispondente all'ID specificato.
     * @throws EntityNotFoundException se nessun utente con l'id inserito è presente nel database.
     * @throws AccessDeniedException   Se l'utente non è autorizzato ad accedere ai dati.
     */
    public Utente getUserData(long id) throws EntityNotFoundException, AccessDeniedException {
        utenteService.existsById(id); //
        checkUserAuthorization(id); // Verifica l'autorizzazione dell'utente
        return utenteService.getUtenteById(id);
    }

    /**
     * Elimina i dati di un utente specifico.
     *
     * @param id ID dell'utente da eliminare.
     * @throws EntityNotFoundException se nessun utente con l'id inserito è presente nel database.
     * @throws AccessDeniedException   Se l'utente non è autorizzato a eliminare i dati.
     */
    public void deleteUserData(long id) throws EntityNotFoundException, AccessDeniedException {
        utenteService.existsById(id);
        checkUserAuthorization(id);
        utenteService.deleteUtente(id);
    }

    /**
     * Aggiorna i dati di un utente specifico.
     *
     * @param utente Oggetto contenente i nuovi dati dell'utente.
     * @param id     ID dell'utente da aggiornare.
     * @throws EntityNotFoundException se nessun utente con l'id inserito è presente nel database.
     * @throws AccessDeniedException   Se l'utente non è autorizzato ad aggiornare i dati.
     */
    public void updateUserData(Utente utente, long id) throws EntityNotFoundException, AccessDeniedException {
        utenteService.existsById(id);
        checkUserAuthorization(id);
        utente.setId(id);
        utenteService.updateUtente(utente);
    }

    /**
     * Recupera un elenco di tutti gli utenti con informazioni riassuntive.
     *
     * @return Una lista di oggetti UtenteSummaryDTO contenenti informazioni riassuntive sugli utenti.
     */
    public List<UtenteSummaryDTO> getAllUserSummaries() {
        return utenteService.getAllUtenteSummaries();
    }

    /**
     * Verifica se l'utente corrente è autorizzato ad accedere ai dati dell'utente richiesto.
     *
     * @param id ID dell'utente di cui si vogliono accedere i dati.
     * @throws AccessDeniedException Se l'utente non è autorizzato.
     */
    private void checkUserAuthorization(long id) throws AccessDeniedException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new AccessDeniedException("Utente non autenticato.");
        }

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        boolean isSameUser = userPrincipal.getUserID() == id;
        boolean isAdmin = userPrincipal.hasRole("ROLE_ADMIN");

        if (!isSameUser && !isAdmin) {
            throw new AccessDeniedException("Non sei autorizzato ad accedere ai dati di questo utente.");
        }
    }
//TODO: possibilità di unire checkUserAuthorization e getAuthorizedUser, non lo faccio perchè non ho capito al meglio il funzionamento id checkUserAuthorization, se quello sotto non serve, cancellare

@Override
    public Utente getAuthorizedUser() throws AccessDeniedException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();


        if (authentication == null || authentication.getPrincipal() == null) {
            throw new AccessDeniedException("Utente non autenticato.");
        }

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return utenteService.getUtenteById(userPrincipal.getUserID());
    }

    @Override
    public long   getAuthorizedUserId() throws AccessDeniedException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();


        if (authentication == null || authentication.getPrincipal() == null) {
            throw new AccessDeniedException("Utente non autenticato.");
        }

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUserID();
    }

    @Override
    public String   getAuthorizedUserEmail() throws AccessDeniedException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();


        if (authentication == null || authentication.getPrincipal() == null) {
            throw new AccessDeniedException("Utente non autenticato.");
        }

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        return userPrincipal.getUsername();
    }


}