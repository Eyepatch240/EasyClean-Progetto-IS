package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import io.jsonwebtoken.Claims;

import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.test.context.TestPropertySource;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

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
        // Imposta la chiave segreta per i test
        Field secretKeyField = JWTServiceImpl.class.getDeclaredField("secretKey");
        secretKeyField.setAccessible(true);
        secretKeyField.set(jwtService, secretKey);
    }

    @Test
    void generateAccessToken_Success() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateAccessToken(utente);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void generateRefreshToken_Success() {
        Utente utente = new Utente();
        utente.setId(1L);
        utente.setEmail("test@example.com");

        String token = jwtService.generateRefreshToken(utente);

        assertNotNull(token);
        assertFalse(token.isEmpty());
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
