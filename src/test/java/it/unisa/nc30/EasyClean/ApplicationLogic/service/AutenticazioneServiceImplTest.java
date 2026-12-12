package it.unisa.nc30.EasyClean.ApplicationLogic.service;


import it.unisa.nc30.EasyClean.ApplicationLogic.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Provincia;
import it.unisa.nc30.EasyClean.StorageLogic.model.RefreshToken;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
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
        try (AutoCloseable mocks = MockitoAnnotations.openMocks(this)) {
            // Il blocco try-with-resources garantisce che le risorse vengano chiuse automaticamente
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize mocks", e);
        }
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
    void login_ThrowsException_WhenUserNotFound() {
        AccessoRequest accessoRequest = new AccessoRequest();
        accessoRequest.setEmail("nonexistent@example.com");
        accessoRequest.setPassword("password");

        when(utenteService.getUtenteByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class, () -> service.login(accessoRequest, response));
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
    void updateUser_ThrowsException_WhenEmailIsModified() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setEmail("newemail@example.com");

        assertThrows(IllegalArgumentException.class, () -> service.updateUser(request, 1L));
    }

    @Test
    void updateUser_ThrowsException_WhenPasswordsDoNotMatch() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setPassword("newPassword");
        request.setRepeatPassword("differentPassword");

        assertThrows(PasswordMismatchException.class, () -> service.updateUser(request, 1L));
    }

    @Test
    void updateUser_ThrowsException_WhenNotNullEmail() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setPassword("newPassword1!");
        request.setRepeatPassword("newPassword1!");
        request.setOldPassword("wrongOldPassword1!");
        request.setEmail("test@example.com");

        Utente utente = new Utente();
        utente.setEmail("test@example.com");
        utente.setPassword(encoder.encode("correctOldPassword"));

        when(utenteService.getUtenteByEmail("test@example.com")).thenReturn(Optional.of(utente));

        assertThrows(IllegalArgumentException.class, () -> service.updateUser(request, 1L));
    }

    @Test
    void briefUpdateCheck_ThrowsException_WhenOldPasswordIsIncorrect() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setPassword("newPassword1!");
        request.setRepeatPassword("newPassword1!");
        request.setOldPassword("wrongOldPassword1!");

        Utente utente = new Utente();
        utente.setPassword("encodedCorrectOldPassword");

        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        when(userPrincipal.getUtente()).thenReturn(utente);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(encoder.matches("wrongOldPassword1!", "encodedCorrectOldPassword")).thenReturn(false);

        assertThrows(PasswordMismatchException.class, () -> service.briefUpdateCheck(request));
    }

    @Test
    void briefUpdateCheck_DoesNotThrow_WhenOldPasswordIsCorrect() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setPassword("newPassword1!");
        request.setRepeatPassword("newPassword1!");
        request.setOldPassword("correctOldPassword");

        Utente utente = new Utente();
        utente.setPassword("encodedCorrectOldPassword");

        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        when(userPrincipal.getUtente()).thenReturn(utente);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(encoder.matches("correctOldPassword", "encodedCorrectOldPassword")).thenReturn(true);

        assertDoesNotThrow(() -> service.briefUpdateCheck(request));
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

    @Test
    void refreshAccessToken_ExtractsRefreshTokenFromCookies() {
        // Crea un cookie con il refresh token
        Cookie refreshTokenCookie = new Cookie("refreshToken", "token");
        when(request.getCookies()).thenReturn(new Cookie[]{refreshTokenCookie});

        // Crea un refresh token valido
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(1)); // Assicuriamoci che il token non sia scaduto
        Utente utente = new Utente();
        refreshToken.setUtente(utente);

        // Simula il comportamento del jwtService
        when(jwtService.findByToken("token")).thenReturn(Optional.of(refreshToken));

        // Esegui il metodo
        service.refreshAccessToken(request, response);

        // Verifica che il refresh token sia stato estratto correttamente
        verify(jwtService, times(1)).findByToken("token");
    }

    @Test
    void refreshAccessToken_ThrowsException_WhenRefreshTokenIsMissing() {
        // Nessun cookie presente
        when(request.getCookies()).thenReturn(null);

        // Verifica che venga lanciata un'eccezione
        assertThrows(IllegalArgumentException.class, () -> service.refreshAccessToken(request, response));
    }

    @Test
    void refreshAccessToken_ThrowsException_WhenRefreshTokenIsExpired() {
        Cookie refreshTokenCookie = new Cookie("refreshToken", "expiredToken");
        when(request.getCookies()).thenReturn(new Cookie[]{refreshTokenCookie});

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setExpiresAt(LocalDateTime.now().minusDays(1));

        when(jwtService.findByToken("expiredToken")).thenReturn(Optional.of(refreshToken));

        assertThrows(IllegalArgumentException.class, () -> service.refreshAccessToken(request, response));
    }

    @Test
    void mapToUtente_Success() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setCellulare("3803846534");
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("Città");
        request.setVia("Via");
        request.setPassword("password");

        when(encoder.encode("password")).thenReturn("encodedPassword");

        Utente utente = service.mapToUtente(request);

        assertEquals("Nome", utente.getNome());
        assertEquals("Cognome", utente.getCognome());
        assertEquals("3803846534", utente.getCellulare());
        assertNotNull(utente.getIndirizzo());
        assertEquals(Provincia.BOLOGNA, utente.getIndirizzo().getProvincia());
        assertEquals("Città", utente.getIndirizzo().getCitta());
        assertEquals("Via", utente.getIndirizzo().getVia());
        assertEquals("encodedPassword", utente.getPassword());
    }

    @Test
    void mapToUtente_MapsIndirizzo_WhenFieldsArePresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("Città");
        request.setVia("Via");

        Utente utente = service.mapToUtente(request);

        assertNotNull(utente.getIndirizzo());
        assertEquals(Provincia.BOLOGNA, utente.getIndirizzo().getProvincia());
        assertEquals("Città", utente.getIndirizzo().getCitta());
        assertEquals("Via", utente.getIndirizzo().getVia());
    }


    @Test
    void mapToUtente_MapsIndirizzo_WhenProvinciaAndCittaAndViaArePresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("Città");
        request.setVia("Via");

        Utente utente = service.mapToUtente(request);

        assertNotNull(utente.getIndirizzo());
        assertEquals(Provincia.BOLOGNA, utente.getIndirizzo().getProvincia());
        assertEquals("Città", utente.getIndirizzo().getCitta());
        assertEquals("Via", utente.getIndirizzo().getVia());
    }

    @Test
    void mapToUtente_MapsIndirizzo_WhenProvinciaAndCittaArePresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("Città");

        Utente utente = service.mapToUtente(request);

        assertNotNull(utente.getIndirizzo());
        assertEquals(Provincia.BOLOGNA, utente.getIndirizzo().getProvincia());
        assertEquals("Città", utente.getIndirizzo().getCitta());
        assertNull(utente.getIndirizzo().getVia());
    }

    @Test
    void mapToUtente_MapsIndirizzo_WhenProvinciaAndViaArePresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setProvincia(Provincia.BOLOGNA);
        request.setVia("Via");

        Utente utente = service.mapToUtente(request);

        assertNotNull(utente.getIndirizzo());
        assertEquals(Provincia.BOLOGNA, utente.getIndirizzo().getProvincia());
        assertNull(utente.getIndirizzo().getCitta());
        assertEquals("Via", utente.getIndirizzo().getVia());
    }

    @Test
    void mapToUtente_MapsIndirizzo_WhenOnlyProvinciaIsPresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setProvincia(Provincia.BOLOGNA);

        Utente utente = service.mapToUtente(request);

        assertNotNull(utente.getIndirizzo());
        assertEquals(Provincia.BOLOGNA, utente.getIndirizzo().getProvincia());
        assertNull(utente.getIndirizzo().getCitta());
        assertNull(utente.getIndirizzo().getVia());
    }

    @Test
    void mapToUtente_MapsIndirizzo_WhenOnlyCittaIsPresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setCitta("Città");

        Utente utente = service.mapToUtente(request);

        assertNotNull(utente.getIndirizzo());
        assertNull(utente.getIndirizzo().getProvincia());
        assertEquals("Città", utente.getIndirizzo().getCitta());
        assertNull(utente.getIndirizzo().getVia());
    }

    @Test
    void mapToUtente_MapsIndirizzo_WhenOnlyViaIsPresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setVia("Via");

        Utente utente = service.mapToUtente(request);

        assertNotNull(utente.getIndirizzo());
        assertNull(utente.getIndirizzo().getProvincia());
        assertNull(utente.getIndirizzo().getCitta());
        assertEquals("Via", utente.getIndirizzo().getVia());
    }

    @Test
    void mapToUtente_DoesNotMapIndirizzo_WhenNoFieldsArePresent() {
        UtenteFormRequest request = new UtenteFormRequest();

        Utente utente = service.mapToUtente(request);

        assertNull(utente.getIndirizzo());
    }

    @Test
    void mapToIndirizzo_Success() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("Città");
        request.setVia("Via");

        Indirizzo indirizzo = service.mapToIndirizzo(request);

        assertEquals(Provincia.BOLOGNA, indirizzo.getProvincia());
        assertEquals("Città", indirizzo.getCitta());
        assertEquals("Via", indirizzo.getVia());
    }
}