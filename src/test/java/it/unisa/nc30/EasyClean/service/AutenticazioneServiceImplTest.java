package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.model.RefreshToken;
import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AutenticazioneServiceImplTest {

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private JWTServiceImpl jwtService;

    @Mock
    private UtenteService utenteService;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private AutenticazioneServiceImpl service;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void login_Success() {
        AccessoRequest accessoRequest = new AccessoRequest();
        accessoRequest.setEmail("test@example.com");
        accessoRequest.setPassword("password");

        Utente utente = new Utente();
        utente.setEmail("test@example.com");

        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));
        when(utenteService.getUtenteByEmail("test@example.com")).thenReturn(Optional.of(utente));
        doNothing().when(jwtService).saveToken(any(RefreshToken.class));

        service.login(accessoRequest, response);

        verify(response, times(2)).addHeader(eq("Set-Cookie"), anyString());
    }

    @Test
    void login_Failure() {
        AccessoRequest accessoRequest = new AccessoRequest();
        accessoRequest.setEmail("test@example.com");
        accessoRequest.setPassword("password");

        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new org.springframework.security.core.AuthenticationException("Authentication failed") {
                });

        assertThrows(org.springframework.security.core.AuthenticationException.class, () -> service.login(accessoRequest, response));
    }

    @Test
    void logout_Success() {
        Cookie refreshTokenCookie = new Cookie("refreshToken", "token");
        when(request.getCookies()).thenReturn(new Cookie[]{refreshTokenCookie});
        when(jwtService.findByToken("token")).thenReturn(Optional.of(new RefreshToken()));

        service.logout(request, response);

        verify(response, times(2)).addHeader(eq("Set-Cookie"), anyString());
        verify(jwtService, times(1)).deleteToken(any(RefreshToken.class));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void getUser_Success() {
        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        Utente utente = new Utente();
        utente.setEmail("test@example.com");

        when(userPrincipal.getUtente()).thenReturn(utente);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UtenteProfileDTO result = service.getUser();

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    void getUserById_Success() {
        Utente utente = new Utente();
        utente.setEmail("test@example.com");

        when(utenteService.getUtenteById(1L)).thenReturn(utente);

        UtenteProfileDTO result = service.getUser(1L);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    void getUserById_NotFound() {
        when(utenteService.getUtenteById(1L)).thenThrow(new EntityNotFoundException());

        assertThrows(EntityNotFoundException.class, () -> service.getUser(1L));
    }

    @Test
    void updateUser_Success() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("UpdatedName");

        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        when(userPrincipal.getUserID()).thenReturn(1L);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Utente utente = new Utente();
        utente.setId(1L);
        utente.setNome("UpdatedName");

        when(utenteService.getUtenteByEmail(anyString())).thenReturn(Optional.of(utente));
        when(encoder.encode(anyString())).thenReturn("encodedPassword");

        service.updateUser(request);

        verify(utenteService, times(1)).updateUtente(any(Utente.class));
    }

    @Test
    void updateUser_Failure() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setPassword("newPassword");
        request.setRepeatPassword("differentPassword");

        assertThrows(PasswordMismatchException.class, () -> service.updateUser(request));
    }

    @Test
    void deleteUser_Success() {
        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        when(userPrincipal.getUserID()).thenReturn(1L);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        service.deleteUser();

        verify(utenteService, times(1)).deleteUtente(1L);
        verify(jwtService, times(1)).deleteAllByUtente_Id(1L);
    }

    @Test
    void deleteUserById_Success() {
        service.deleteUser(1L);

        verify(utenteService, times(1)).deleteUtente(1L);
        verify(jwtService, times(1)).deleteAllByUtente_Id(1L);
    }

    @Test
    void getAllUserSummaries_Success() {
        List<UtenteSummaryDTO> summaries = Collections.singletonList(new UtenteSummaryDTO());
        when(utenteService.getAllUtenteSummaries()).thenReturn(summaries);

        List<UtenteSummaryDTO> result = service.getAllUserSummaries();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void refreshAccessToken_Success() {
        Cookie refreshTokenCookie = new Cookie("refreshToken", "token");
        when(request.getCookies()).thenReturn(new Cookie[]{refreshTokenCookie});
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(1));
        Utente utente = new Utente();
        refreshToken.setUtente(utente);

        when(jwtService.findByToken("token")).thenReturn(Optional.of(refreshToken));

        service.refreshAccessToken(request, response);

        verify(response, times(1)).addHeader(eq("Set-Cookie"), anyString());
    }

    @Test
    void refreshAccessToken_Failure() {
        when(request.getCookies()).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.refreshAccessToken(request, response));
    }
}