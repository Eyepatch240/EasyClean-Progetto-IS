package it.unisa.nc30.EasyClean.security;

import it.unisa.nc30.EasyClean.service.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro per la gestione dell'autenticazione basata su JWT.
 * Questo filtro viene eseguito una volta per ogni richiesta e verifica la presenza e la validità del token JWT.
 */
@Component
public class JWTFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTFilter.class);

    private final JWTService jwtService;
    private final ApplicationContext context;

    /**
     * Costruttore per inizializzare il filtro con i servizi necessari.
     *
     * @param jwtService Il servizio per la gestione dei token JWT.
     * @param context Il contesto dell'applicazione Spring.
     */
    public JWTFilter(JWTService jwtService, ApplicationContext context) {
        this.jwtService = jwtService;
        this.context = context;
    }

    /**
     * Metodo che esegue la logica del filtro per ogni richiesta.
     * Estrae il token JWT dall'header della richiesta, lo valida e imposta l'autenticazione nel contesto di sicurezza.
     *
     * @param request La richiesta HTTP.
     * @param response La risposta HTTP.
     * @param filterChain La catena di filtri da eseguire.
     * @throws ServletException Se si verifica un errore durante l'elaborazione della richiesta.
     * @throws IOException Se si verifica un errore di I/O durante l'elaborazione della richiesta.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        logger.debug("Processing request for JWT validation");

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String email = null;

        // Estrae il token dall'header Authorization
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            email = jwtService.extractEmail(token);
            logger.debug("Extracted email from token: {}", email);
        }

        // Valida il token e imposta l'autenticazione nel SecurityContext
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = context.getBean(InternalUserDetailService.class)
                    .loadUserByUsername(email);
            logger.debug("Loaded user details for email: {}", email);

            if (jwtService.validateToken(token, userDetails)) {
                logger.debug("Token is valid for email: {}", email);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null,
                                userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                logger.debug("Token is invalid for email: {}", email);
            }
        }

        // Continua la catena di filtri
        filterChain.doFilter(request, response);
    }

}