package it.unisa.nc30.EasyClean.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import it.unisa.nc30.EasyClean.model.RefreshToken;
import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.repo.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

@Service
public class JWTServiceImpl {

    private static final Logger logger = LoggerFactory.getLogger(JWTServiceImpl.class);

    @Value("${jwt.secret-key}")
    private String secretKey;

    private final RefreshTokenRepository repo;

    public JWTServiceImpl(RefreshTokenRepository repo) {
        this.repo = repo;
    }

    /**
     * Genera un token JWT per l'email specificata.
     *
     * @param utente i dati dell'utente che ha effettuato il login.
     * @return Il token JWT generato.
     */
    public String generateAccessToken(Utente utente) {
        logger.debug("Generazione dell'access token per l'utente: {}", utente.getEmail());
        try {
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", utente.getId()); // Include the user's ID

            String token = Jwts.builder()
                    .claims(claims)
                    .subject(utente.getEmail()) // Use email as the subject
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis() + 10 * 60 * 1000)) // 10 minutes
                    .signWith(getKey())
                    .compact();
            logger.debug("Access token generato: {}", token);
            return token;
        } catch (Exception e) {
            logger.error("Errore nella generazione dell'access token per l'utente: {} - {}", utente.getEmail(), e.getMessage());
            throw new RuntimeException("Errore nella generazione dell'access token", e);
        }
    }

    public String generateRefreshToken(Utente utente) {
        logger.debug("Generazione del refresh token per l'utente: {}", utente.getEmail());
        try {
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", utente.getId()); // Include the user's ID

            String refreshToken = Jwts.builder()
                    .claims(claims)
                    .subject(utente.getEmail()) // Use email as the subject
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis() + 15 * 24 * 60 * 60 * 1000)) // 15 days
                    .signWith(getKey())
                    .compact();

            logger.debug("Refresh token generato: {}", refreshToken);
            return refreshToken;
        } catch (Exception e) {
            logger.error("Errore nella generazione del refresh token per l'utente: {} - {}", utente.getEmail(), e.getMessage());
            throw new RuntimeException("Errore nella generazione del refresh token", e);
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

    public void saveToken(RefreshToken token) {
        repo.save(token);
    }

    public void deleteToken(RefreshToken token) {
        repo.delete(token);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return repo.findByToken(token);
    }

    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    public void cleanupExpiredTokens() {
        repo.deleteExpiredTokens(LocalDateTime.now());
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