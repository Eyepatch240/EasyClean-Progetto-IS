package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.exception.UserAlreadyRegisteredException;
import it.unisa.nc30.EasyClean.model.Provincia;
import it.unisa.nc30.EasyClean.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class RegistrazioneServiceImplTest {

    @InjectMocks
    private RegistrazioneServiceImpl service;

    @Mock
    private UtenteServiceImpl utenteService;

    @Mock
    private IndirizzoServiceImpl indirizzoService;

    @Mock
    private PasswordEncoder encoder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registrazioneUtenteWithValidData() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);

        when(utenteService.getUtenteByEmail(any(String.class))).thenReturn(java.util.Optional.empty());
        when(encoder.encode(any(String.class))).thenReturn("encodedPassword");

        assertDoesNotThrow(() -> service.registrazioneUtente(request));
    }

    @Test
    void registrazioneUtenteWithPasswordMismatch() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("differentPassword");
        request.setProvincia(Provincia.BOLOGNA);


        assertThrows(PasswordMismatchException.class, () -> service.registrazioneUtente(request));
    }

    @Test
    void registrazioneUtenteWithExistingEmail() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);


        when(utenteService.getUtenteByEmail(any(String.class))).thenReturn(java.util.Optional.of(new Utente()));

        assertThrows(UserAlreadyRegisteredException.class, () -> service.registrazioneUtente(request));
    }

    @Test
    void registrazioneUtenteWithInvalidData() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);


        assertThrows(IllegalArgumentException.class, () -> service.registrazioneUtente(request));
    }
}