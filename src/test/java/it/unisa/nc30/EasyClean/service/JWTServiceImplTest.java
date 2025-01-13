package it.unisa.nc30.EasyClean.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import it.unisa.nc30.EasyClean.model.RefreshToken;
import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.repo.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.test.context.TestPropertySource;

import javax.crypto.SecretKey;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class JWTServiceImplTest {

    @Value("${test.jwt.secret-key}")
    private String secretKey;

    @Mock
    private RefreshTokenRepository repo;

    @InjectMocks
    private JWTServiceImpl jwtService;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        Field secretKeyField = JWTServiceImpl.class.getDeclaredField("secretKey");
        secretKeyField.setAccessible(true);
        secretKeyField.set(jwtService, secretKey); // Imposta la chiave segreta per i test
    }

    @Test
    void generateAccessToken_Success() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateAccessToken(utente);

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    void generateRefreshToken_Success() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateRefreshToken(utente);

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    void extractEmail_Success() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateAccessToken(utente);
        String email = jwtService.extractEmail(token);

        assertEquals("test@example.com", email);
    }

    @Test
    void validateToken_Success() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateAccessToken(utente);
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("test@example.com");

        boolean isValid = jwtService.validateToken(token, userDetails);

        assertTrue(isValid);
    }

    @Test
    void validateToken_Failure() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateAccessToken(utente);
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("wrong@example.com");

        boolean isValid = jwtService.validateToken(token, userDetails);

        assertFalse(isValid);
    }

    @Test
    void isTokenExpired_Success() throws Exception {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateAccessToken(utente);

        Method isTokenExpiredMethod = JWTServiceImpl.class.getDeclaredMethod("isTokenExpired", String.class);
        isTokenExpiredMethod.setAccessible(true);
        boolean isExpired = (boolean) isTokenExpiredMethod.invoke(jwtService, token);

        assertFalse(isExpired);
    }

    @Test
    void extractAllClaims_Success() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateAccessToken(utente);
        Claims claims = jwtService.extractAllClaims(token);

        assertNotNull(claims);
        assertEquals("test@example.com", claims.getSubject());
    }
}
