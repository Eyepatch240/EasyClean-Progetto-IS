package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.service.AutenticazioneService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

class AutenticazioneControllerTest {

    @Mock
    private AutenticazioneService service;

    @InjectMocks
    private AutenticazioneController controller;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void login_Success() throws Exception {
        AccessoRequest accessoRequest = new AccessoRequest();
        doNothing().when(service).login(accessoRequest, response);

        ResponseEntity<String> result = controller.login(accessoRequest, response);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Login avvenuto con successo.", result.getBody());
    }

    @Test
    void login_Failure() throws Exception {
        AccessoRequest accessoRequest = new AccessoRequest();
        doThrow(new RuntimeException("Errore di login")).when(service).login(accessoRequest, response);

        ResponseEntity<String> result = controller.login(accessoRequest, response);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Si e' verificato un errore durante il login: Errore di login", result.getBody());
    }

    @Test
    void logout_Success() throws Exception {
        doNothing().when(service).logout(request, response);

        ResponseEntity<String> result = controller.logout(request, response);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Logout avvenuto con successo", result.getBody());
    }

    @Test
    void logout_Failure() throws Exception {
        doThrow(new RuntimeException("Errore di logout")).when(service).logout(request, response);

        ResponseEntity<String> result = controller.logout(request, response);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Si è verificato un errore durante il logout: Errore di logout", result.getBody());
    }

    @Test
    void getAuthenticatedUser_Success() throws Exception {
        UtenteProfileDTO utenteProfileDTO = new UtenteProfileDTO();
        when(service.getUser()).thenReturn(utenteProfileDTO);

        ResponseEntity<?> result = controller.getAuthenticatedUser();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(utenteProfileDTO, result.getBody());
    }

    @Test
    void getAuthenticatedUser_Failure() throws Exception {
        when(service.getUser()).thenThrow(new RuntimeException("Errore di recupero utente"));

        ResponseEntity<?> result = controller.getAuthenticatedUser();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Errore di recupero utente", result.getBody());
    }

    @Test
    void updateAuthenticatedUser_Success() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        doNothing().when(service).updateUser(request);

        ResponseEntity<String> result = controller.updateAuthenticatedUser(request);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertEquals("", result.getBody());
    }

    @Test
    void updateAuthenticatedUser_Failure() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        doThrow(new RuntimeException("Errore di aggiornamento utente")).when(service).updateUser(request);

        ResponseEntity<String> result = controller.updateAuthenticatedUser(request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Errore di aggiornamento utente", result.getBody());
    }

    @Test
    void deleteAuthenticatedUser_Success() throws Exception {
        doNothing().when(service).deleteUser();

        ResponseEntity<String> result = controller.deleteAuthenticatedUser();

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertEquals("", result.getBody());
    }

    @Test
    void deleteAuthenticatedUser_Failure() throws Exception {
        doThrow(new RuntimeException("Errore di eliminazione utente")).when(service).deleteUser();

        ResponseEntity<String> result = controller.deleteAuthenticatedUser();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Errore di eliminazione utente", result.getBody());
    }

    @Test
    void refreshAccessToken() {
        doNothing().when(service).refreshAccessToken(request, response);

        controller.RefreshAccessToken(request, response);

        verify(service, times(1)).refreshAccessToken(request, response);
    }

    @Test
    void getUser_Success() throws Exception {
        UtenteProfileDTO utenteProfileDTO = new UtenteProfileDTO();
        when(service.getUser(1L)).thenReturn(utenteProfileDTO);

        ResponseEntity<?> result = controller.getUser(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(utenteProfileDTO, result.getBody());
    }

    @Test
    void getUser_Failure() throws Exception {
        when(service.getUser(1L)).thenThrow(new RuntimeException("Errore di recupero utente"));

        ResponseEntity<?> result = controller.getUser(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Errore di recupero utente", result.getBody());
    }

    @Test
    void updateUser_Success() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        doNothing().when(service).updateUser(request, 1L);

        ResponseEntity<String> result = controller.updateUser(request, 1L);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertEquals("Dati aggiornati con successo.", result.getBody());
    }

    @Test
    void updateUser_Failure() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        doThrow(new RuntimeException("Errore di aggiornamento utente")).when(service).updateUser(request, 1L);

        ResponseEntity<String> result = controller.updateUser(request, 1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Errore di aggiornamento utente", result.getBody());
    }

    @Test
    void deleteUser_Success() throws Exception {
        doNothing().when(service).deleteUser(1L);

        ResponseEntity<String> result = controller.deleteUser(1L);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertEquals("Eliminazione avvenuta con successo.", result.getBody());
    }

    @Test
    void deleteUser_Failure() throws Exception {
        doThrow(new RuntimeException("Errore di eliminazione utente")).when(service).deleteUser(1L);

        ResponseEntity<String> result = controller.deleteUser(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Errore di eliminazione utente", result.getBody());
    }

    @Test
    void getAllUsers_Success() throws Exception {
        List<UtenteSummaryDTO> userSummaries = Collections.singletonList(new UtenteSummaryDTO());
        when(service.getAllUserSummaries()).thenReturn(userSummaries);

        ResponseEntity<?> result = controller.getAllUsers();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(userSummaries, result.getBody());
    }

    @Test
    void getAllUsers_Failure() throws Exception {
        when(service.getAllUserSummaries()).thenThrow(new RuntimeException("Errore di recupero utenti"));

        ResponseEntity<?> result = controller.getAllUsers();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("Errore di recupero utenti", result.getBody());
    }
}