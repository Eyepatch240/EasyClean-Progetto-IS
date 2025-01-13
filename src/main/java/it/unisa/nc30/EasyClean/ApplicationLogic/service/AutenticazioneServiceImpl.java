package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.RefreshToken;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AutenticazioneServiceImpl implements AutenticazioneService {

    private final AuthenticationManager authManager;
    private final JWTServiceImpl jwtService;
    private final UtenteService utenteService;
    private final PasswordEncoder encoder;
    private static final Logger logger = LoggerFactory.getLogger(AutenticazioneServiceImpl.class);

    public AutenticazioneServiceImpl(AuthenticationManager authManager, JWTServiceImpl jwtService, PasswordEncoder encoder,
                                     UtenteService utenteService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.encoder = encoder;
        this.utenteService = utenteService;
    }

    public void login(AccessoRequest request, HttpServletResponse response) {
        verify(request);

        Utente utente = utenteService.getUtenteByEmail(request.getEmail())
                .orElseThrow(() -> new AuthenticationException("User not found with email: " + request.getEmail()) {
                });

        attachAccessToken(utente, response);
        attachRefreshToken(utente, response);
    }

    private void verify(AccessoRequest request) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            logger.info("Autenticazione riuscita per l'utente: {}", request.getEmail());
        } catch (AuthenticationException e) {
            logger.error("Autenticazione fallita per l'utente: {}", request.getEmail(), e);
            throw new AuthenticationException("Autenticazione fallita per l'utente: " + request.getEmail(), e) {
            };
        }
    }

    private void attachAccessToken(Utente utente, HttpServletResponse response) {
        String accessToken = jwtService.generateAccessToken(utente);
        addSecureCookie(response, "accessToken", accessToken, 600);
    }

    private void attachRefreshToken(Utente utente, HttpServletResponse response) {
        String refreshTokenString = jwtService.generateRefreshToken(utente);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenString)
                .utente(utente)
                .expiresAt(LocalDateTime.now().plusDays(15))
                .build();

        jwtService.saveToken(refreshToken);
        addSecureCookie(response, "refreshToken", refreshTokenString, 15 * 24 * 60 * 60);
    }

    private void addSecureCookie(HttpServletResponse response, String name, String value, int maxAgeSeconds) {
        String cookieHeader = String.format(
                "%s=%s; Path=/; SameSite=None; HttpOnly; Max-Age=%d; Secure",
                name, value, maxAgeSeconds
        );
        response.addHeader("Set-Cookie", cookieHeader);
    }


    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        // Invalidate accessToken cookie
        response.addHeader("Set-Cookie", "accessToken=; Path=/; SameSite=None; HttpOnly; Secure; Max-Age=0");

        // Invalidate refreshToken cookie
        response.addHeader("Set-Cookie", "refreshToken=; Path=/; SameSite=None; HttpOnly; Secure; Max-Age=0");

        // Delete the refreshToken from the database
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie toDelete : cookies) {
                if (toDelete.getName().equals("refreshToken")) {
                    RefreshToken refreshToken = jwtService.findByToken(toDelete.getValue()).orElseThrow();
                    jwtService.deleteToken(refreshToken);
                }
            }
        }

        // Clear the security context
        SecurityContextHolder.clearContext();

        // Log the logout event
        logger.info("User logged out. Access and refresh tokens invalidated.");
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


    protected void briefUpdateCheck(UtenteFormRequest request) {
        if (request.getEmail() != null) {
            throw new IllegalArgumentException("L'email non può essere modificata.");
        }
        // Verifica che le password coincidano, se presenti
        if (StringUtils.hasText(request.getPassword())) {
            if (!request.getPassword().equals(request.getRepeatPassword())) {
                throw new PasswordMismatchException("Password e ripeti password devono essere uguali.");
            }

            // Recupera l'autenticazione corrente dal contesto di sicurezza
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            // Ottiene l'utente principale dall'autenticazione
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            String oldPassword = request.getOldPassword();
            oldPassword = encoder.encode(oldPassword);
            if (!oldPassword.equals(userPrincipal.getPassword())) {
                throw new PasswordMismatchException("La vecchia password è sbagliata.");
            }
        }
    }


    @Transactional
    @Override
    public void deleteUser() {

        // Recupera l'autenticazione corrente dal contesto di sicurezza
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Ottiene l'utente principale dall'autenticazione
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();



        jwtService.deleteAllByUtente_Id(userPrincipal.getUserID());

        // Elimina l'utente dal database
        utenteService.deleteUtente(userPrincipal.getUserID());

    }


    @Transactional
    @Override
    public void deleteUser(long id) throws EntityNotFoundException {

        jwtService.deleteAllByUtente_Id(id);

        // Elimina l'utente dal database
        utenteService.deleteUtente(id);

    }


    @Override
    public List<UtenteSummaryDTO> getAllUserSummaries() {
        // Recupera tutti i riepiloghi degli utenti dal database
        return utenteService.getAllUtenteSummaries();
    }

    @Override
    public void refreshAccessToken(HttpServletRequest request, HttpServletResponse response) {
        // Extract the refresh token from the cookies
        Cookie[] cookies = request.getCookies();
        String refreshTokenString = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("refreshToken")) {
                    refreshTokenString = cookie.getValue();
                    break;
                }
            }
        }

        if (refreshTokenString == null) {
            throw new IllegalArgumentException("Refresh token is missing.");
        }

        // Look up the refresh token in the database
        RefreshToken refreshToken = jwtService.findByToken(refreshTokenString)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired refresh token."));

        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            jwtService.deleteToken(refreshToken);
            throw new IllegalArgumentException("The Refresh token has expired.");
        }

        // Get the associated user
        Utente utente = refreshToken.getUtente();

        // Attach a new access token to the response
        attachAccessToken(utente, response);
    }

    private UtenteProfileDTO mapToUtenteProfileDTO(Utente utente) {
        return new UtenteProfileDTO(
                utente.isAdmin(),
                utente.getEmail(),
                utente.getNome(),
                utente.getCognome(),
                utente.getIndirizzo(),
                utente.getCellulare()
        );
    }


    protected Utente mapToUtente(UtenteFormRequest request) {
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


    protected Indirizzo mapToIndirizzo(UtenteFormRequest request) {
        Indirizzo indirizzo = new Indirizzo();

        indirizzo.setProvincia(request.getProvincia());
        indirizzo.setCitta(request.getCitta());
        indirizzo.setVia(request.getVia());

        return indirizzo;
    }

}
