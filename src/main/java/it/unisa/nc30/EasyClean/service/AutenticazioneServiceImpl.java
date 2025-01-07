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

@Service
public class AutenticazioneServiceImpl implements AutenticazioneService {

    @Value("${jwt.expiration-time}")
    private long expirationTime;

    private final AuthenticationManager authManager;
    private final JWTServiceImpl jwtService;
    private final PasswordEncoder encoder;
    private static final Logger logger = LoggerFactory.getLogger(AutenticazioneServiceImpl.class);
    private final UtenteService utenteService;

    public AutenticazioneServiceImpl(AuthenticationManager authManager, JWTServiceImpl jwtService, PasswordEncoder encoder,
                                     UtenteService utenteService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.encoder = encoder;
        this.utenteService = utenteService;
    }

    @Override
    public boolean verify(AccessoRequest request) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            logger.info("Autenticazione riuscita per l'utente: {}", request.getEmail());
            return true;
        } catch (AuthenticationException e) {
            logger.error("Autenticazione fallita per l'utente: {}", request.getEmail(), e);
            return false;
        }
    }

    @Override
    public void attachToken(AccessoRequest accessoRequest, HttpServletResponse response) {
        Utente utente = utenteService.getUtenteByEmail(accessoRequest.getEmail()).orElseThrow();
        String jwtToken = jwtService.generateToken(utente);
        String cookieHeader = String.format(
                "jwtToken=%s; Path=/; SameSite=None; httpOnly; Max-Age=%d; Secure",
                jwtToken,
                expirationTime
        );
        response.addHeader("Set-Cookie", cookieHeader);
    }

    @Override
    public void logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwtToken", null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        response.addCookie(cookie);
        SecurityContextHolder.clearContext();
    }

    @Override
    public UtenteProfileDTO getUser() {
        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene lo userPrincipal dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Mappa l'utente a un DTO di profilo e lo ritorna
        return mapToUtenteProfileDTO(userPrincipal.getUtente());
    }

    @Override
    public UtenteProfileDTO getUser(long id) throws EntityNotFoundException {
        // Recupera l'utente dal database e lo mappa a un DTO di profilo
        return mapToUtenteProfileDTO(utenteService.getUtenteById(id));
    }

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


    @Override
    public void deleteUser() {
        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene l'utente principale dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Elimina l'utente dal database
        utenteService.deleteUtente(userPrincipal.getUserID());
    }


    @Override
    public void deleteUser(long id) throws EntityNotFoundException {
        // Elimina l'utente dal database
        utenteService.deleteUtente(id);
    }


    @Override
    public List<UtenteSummaryDTO> getAllUserSummaries() {
        // Recupera tutti i riepiloghi degli utenti dal database
        return utenteService.getAllUtenteSummaries();
    }

    private UtenteProfileDTO mapToUtenteProfileDTO(Utente utente) {
        return new UtenteProfileDTO(
                utente.getEmail(),
                utente.getNome(),
                utente.getCognome(),
                utente.getIndirizzo(),
                utente.getCellulare()
        );
    }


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


    private Indirizzo mapToIndirizzo(UtenteFormRequest request) {
        Indirizzo indirizzo = new Indirizzo();

        indirizzo.setProvincia(request.getProvincia());
        indirizzo.setCitta(request.getCitta());
        indirizzo.setVia(request.getVia());

        return indirizzo;
    }

}
