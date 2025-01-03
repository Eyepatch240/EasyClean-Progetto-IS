package it.unisa.nc30.EasyClean.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import it.unisa.nc30.EasyClean.model.Utente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JWTServiceImpl {

    private static final Logger logger = LoggerFactory.getLogger(JWTServiceImpl.class);

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Value("${jwt.expiration-time}")
    private long expirationTime;

    /**
     * Genera un token JWT per l'email specificata.
     *
     * @param utente i dati dell'utente che ha effettuato il login.
     * @return Il token JWT generato.
     */
    public String generateToken(Utente utente) {
        logger.debug("Generazione del token per l'email: {}", utente.toString());
        try {
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", utente.getId());
            String token = Jwts.builder()
                    .claims(claims)
                    .subject(utente.getEmail())
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis() +
                            expirationTime * 1000)) // Converti i secondi in millisecondi
                    .signWith(getKey())
                    .compact();
            logger.debug("Token generato: {}", token);
            return token;
        } catch (Exception e) {
            logger.error("Errore nella generazione del token per l'utente: {} - {}", utente.toString(), e.getMessage());
            throw new RuntimeException("Errore nella generazione del token", e);
        }
    }

    /**
     * Estrae l'email dal token JWT.
     *
     * @param token Il token JWT.
     * @return L'email estratta dal token.
     */
    public String extractEmail(String token) {
        logger.debug("Estrazione dell'email dal token");
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Valida il token JWT rispetto ai dettagli dell'utente forniti.
     *
     * @param token       Il token JWT.
     * @param userDetails L'oggetto UserDetails.
     * @return true se il token è valido, false altrimenti.
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        logger.debug("Validazione del token per l'utente: {}", userDetails.getUsername());
        final String email = extractEmail(token);
        return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Estrae uno specifico claim dal token JWT.
     *
     * @param token          Il token JWT.
     * @param claimsResolver Una funzione per risolvere il claim.
     * @return Il claim estratto.
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Estrae tutti i claim dal token JWT.
     *
     * @param token Il token JWT.
     * @return L'oggetto Claims.
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Verifica se il token JWT è scaduto.
     *
     * @param token Il token JWT.
     * @return true se il token è scaduto, false altrimenti.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Estrae la data di scadenza dal token JWT.
     *
     * @param token Il token JWT.
     * @return La data di scadenza.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Converte la chiave segreta codificata in base64 in un oggetto SecretKey.
     *
     * @return L'oggetto SecretKey.
     */
    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}