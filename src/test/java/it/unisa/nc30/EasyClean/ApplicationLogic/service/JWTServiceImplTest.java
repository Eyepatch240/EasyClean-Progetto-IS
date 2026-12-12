package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import io.jsonwebtoken.Claims;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JWTServiceImplTest {

    private static final String SECRET_KEY = "3KXp7v9yB+EHMcQfTjWnZr4u7xADGJaNdRgUkXp2s5v8y/BE+H+MbQeTh";

    @Mock
    private RefreshTokenRepository repo;

    @InjectMocks
    private JWTServiceImpl jwtService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET_KEY);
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
