package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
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

    /**
     * Costruttore per dependency injection.
     *
     * @param authManager Gestore dell'autenticazione.
     * @param jwtService Servizio per la generazione di token JWT.
     */
    public AutenticazioneServiceImpl(AuthenticationManager authManager, JWTService jwtService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    /**
     * Verifica le credenziali dell'utente e genera un token JWT in caso di successo.
     *
     * @param request Oggetto contenente le credenziali dell'utente.
     * @return Un token JWT se l'autenticazione ha successo, altrimenti "failure".
     */
    public String verify(AccessoRequest request) {
        System.out.println("hello");
        try {
            System.out.println("Attempting to authenticate user: " + request.getEmail());
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            logger.info("Authentication successful for user: {}", request.getEmail());
            return jwtService.generateToken(request.getEmail());
        } catch (AuthenticationException e) {
            System.out.println("Authentication failed for user: " + request.getEmail() + " - " + e.getMessage());
            return "failure";
        }
    }
}
