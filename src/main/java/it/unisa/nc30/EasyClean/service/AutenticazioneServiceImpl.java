package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.model.Utente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * Implementazione del servizio di autenticazione.
 * Gestisce l'autenticazione degli utenti e la generazione di token JWT.
 */
@Service
public class AutenticazioneServiceImpl implements AutenticazioneService {

    private final AuthenticationManager authManager;

    private final JWTService jwtService;

    private static final Logger logger = LoggerFactory.getLogger(
            AutenticazioneServiceImpl.class);
    private final UtenteService utenteService;

    /**
     * Costruttore per dependency injection.
     *
     * @param authManager Gestore dell'autenticazione.
     * @param jwtService Servizio per la generazione di token JWT.
     */
    public AutenticazioneServiceImpl(AuthenticationManager authManager, JWTService jwtService, UtenteService utenteService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.utenteService = utenteService;
    }

    /**
     * Verifica le credenziali dell'utente e genera un token JWT in caso di successo.
     *
     * @param request Oggetto contenente le credenziali dell'utente.
     * @return Un token JWT se l'autenticazione ha successo, altrimenti "failure".
     */
    public String verify(AccessoRequest request) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            logger.info("Authentication successful for user: {}", request.getEmail());
            Utente utente = utenteService.getUtenteByEmail(request.getEmail()).orElseThrow();
            return jwtService.generateToken(utente);
        } catch (AuthenticationException e) {
            return "failure";
        }
    }


}
