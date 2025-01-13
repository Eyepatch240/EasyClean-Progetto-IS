package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import it.unisa.nc30.EasyClean.StorageLogic.model.RefreshToken;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.RefreshTokenRepository;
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

    // Logger per tracciare le operazioni e gli errori
    private static final Logger logger = LoggerFactory.getLogger(JWTServiceImpl.class);

    // Chiave segreta per la firma dei token JWT, caricata dalle proprietà dell'applicazione
    @Value("${jwt.secret-key}")
    private String secretKey;

    // Repository per la gestione dei token di refresh
    private final RefreshTokenRepository repo;

    // Costruttore per l'iniezione delle dipendenze
    public JWTServiceImpl(RefreshTokenRepository repo) {
        this.repo = repo;
    }

    /**
     * Genera un token JWT di accesso per l'utente specificato.
     *
     * @param utente L'oggetto Utente contenente i dati dell'utente.
     * @return Il token JWT generato.
     */
    public String generateAccessToken(Utente utente) {
        logger.debug("Generazione dell'access token per l'utente: {}", utente.getEmail());
        try {
            // Creazione di una mappa per i claim (dati aggiuntivi) del token
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", utente.getId()); // Includi l'ID dell'utente nei claim

            // Costruzione del token JWT
            String token = Jwts.builder()
                    .claims(claims)
                    .subject(utente.getEmail()) // Usa l'email come soggetto del token
                    .issuedAt(new Date(System.currentTimeMillis())) // Data di emissione
                    .expiration(new Date(System.currentTimeMillis() + 10 * 60 * 1000)) // Scadenza dopo 10 minuti
                    .signWith(getKey()) // Firma il token con la chiave segreta
                    .compact(); // Compatta il token in una stringa
            logger.debug("Access token generato: {}", token);
            return token;
        } catch (Exception e) {
            logger.error("Errore nella generazione dell'access token per l'utente: {} - {}", utente.getEmail(), e.getMessage());
            throw new RuntimeException("Errore nella generazione dell'access token", e);
        }
    }

    /**
     * Genera un token JWT di refresh per l'utente specificato.
     *
     * @param utente L'oggetto Utente contenente i dati dell'utente.
     * @return Il token JWT di refresh generato.
     */
    public String generateRefreshToken(Utente utente) {
        logger.debug("Generazione del refresh token per l'utente: {}", utente.getEmail());
        try {
            // Creazione di una mappa per i claim (dati aggiuntivi) del token
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", utente.getId()); // Includi l'ID dell'utente nei claim

            // Costruzione del token JWT di refresh
            String refreshToken = Jwts.builder()
                    .claims(claims)
                    .subject(utente.getEmail()) // Usa l'email come soggetto del token
                    .issuedAt(new Date(System.currentTimeMillis())) // Data di emissione
                    .expiration(new Date(System.currentTimeMillis() + 15 * 24 * 60 * 60 * 1000)) // Scadenza dopo 15 giorni
                    .signWith(getKey()) // Firma il token con la chiave segreta
                    .compact(); // Compatta il token in una stringa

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
     * @param userDetails L'oggetto UserDetails contenente i dettagli dell'utente.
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
     * @return L'oggetto Claims contenente tutti i claim.
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey()) // Verifica il token con la chiave segreta
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Salva un token di refresh nel repository.
     *
     * @param token Il token di refresh da salvare.
     */
    public void saveToken(RefreshToken token) {
        repo.save(token);
    }

    /**
     * Elimina un token di refresh dal repository.
     *
     * @param token Il token di refresh da eliminare.
     */
    public void deleteToken(RefreshToken token) {
        repo.delete(token);
    }

    public void deleteAllByUtente_Id(long id) {
        repo.deleteAllByUtente_Id(id);
    }
    /**
     * Trova un token di refresh nel repository tramite il valore del token.
     *
     * @param token Il valore del token di refresh da cercare.
     * @return Un Optional contenente il token di refresh trovato, se presente.
     */
    public Optional<RefreshToken> findByToken(String token) {
        return repo.findByToken(token);
    }

    /**
     * Pianifica la pulizia giornaliera dei token di refresh scaduti.
     * Questo metodo viene eseguito ogni giorno a mezzanotte.
     */
    @Scheduled(cron = "0 0 0 * * ?") // Eseguito ogni giorno a mezzanotte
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
     * @return La data di scadenza del token.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Converte la chiave segreta codificata in base64 in un oggetto SecretKey.
     *
     * @return L'oggetto SecretKey utilizzato per firmare e verificare i token JWT.
     */
    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

}
