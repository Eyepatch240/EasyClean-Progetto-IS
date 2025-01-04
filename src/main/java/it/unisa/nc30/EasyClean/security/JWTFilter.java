package it.unisa.nc30.EasyClean.security;

import it.unisa.nc30.EasyClean.service.JWTServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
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
@AllArgsConstructor
@Component
public class JWTFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTFilter.class);

    private final JWTServiceImpl jwtService;

    private final ApplicationContext context;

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

        // Skip JWT validation for the login endpoint
        if ("/login".equals(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = null;
        String email = null;

        // Extract the token from the cookies
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwtToken".equals(cookie.getName())) {
                    token = cookie.getValue();
                    email = jwtService.extractEmail(token);
                    logger.debug("Extracted email from token: {}", email);
                    break;
                }
            }
        }

        // Validate the token and set the authentication in the SecurityContext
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
                }
            }

        // Continue the filter chain
        filterChain.doFilter(request, response);
    }

}