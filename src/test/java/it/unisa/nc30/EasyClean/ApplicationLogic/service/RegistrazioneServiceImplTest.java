package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.StorageLogic.model.Provincia;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.exception.PasswordMismatchException;
import it.unisa.nc30.EasyClean.exception.UserAlreadyRegisteredException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;


/**
 * Classe di test per RegistrazioneServiceImpl.
 */
class RegistrazioneServiceImplTest {

    @InjectMocks
    private RegistrazioneServiceImpl service;

    @Mock
    private UtenteService utenteService;

    @Mock
    private IndirizzoService indirizzoService;

    @Mock
    private PasswordEncoder encoder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registrazioneUtente_Success() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);

        when(utenteService.getUtenteByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(encoder.encode(request.getPassword())).thenReturn("encodedPassword");

        service.registrazioneUtente(request);

        verify(indirizzoService, times(1)).createIndirizzo(any());
        verify(utenteService, times(1)).createUtente(any());
    }

    @Test
    void registrazioneUtente_ThrowsPasswordMismatchException() {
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
    void registrazioneUtente_ThrowsUserAlreadyRegisteredException() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);

        when(utenteService.getUtenteByEmail(request.getEmail())).thenReturn(Optional.of(Utente.builder().email(request.getEmail()).nome("Nome").cognome("Cognome").password("password").build()));

        assertThrows(UserAlreadyRegisteredException.class, () -> service.registrazioneUtente(request));
    }

    @Test
    void validateRequest_ThrowsException_WhenNomeIsEmpty() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "Il nome è obbligatorio");
    }

    @Test
    void validateRequest_ThrowsException_WhenCognomeIsEmpty() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "Il cognome è obbligatorio");
    }

    @Test
    void validateRequest_ThrowsException_WhenEmailIsEmpty() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "L'email è obbligatoria");
    }

    @Test
    void validateRequest_ThrowsException_WhenPasswordIsEmpty() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "La password è obbligatoria");
    }

    @Test
    void validateRequest_ThrowsException_WhenRepeatPasswordIsEmpty() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("");
        request.setProvincia(Provincia.BOLOGNA);

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "La ripetizione della password è obbligatoria");
    }

    @Test
    void validateRequest_ThrowsException_WhenProvinciaIsNull() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(null);

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "La provincia è obbligatoria");
    }

    @Test
    void validateRequest_ThrowsException_WhenCittaIsPresentAndViaIsEmpty() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("Città");
        request.setVia("");

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "Se viene inserita la città, deve essere inserita anche la via, e viceversa.");
    }

    @Test
    void validateRequest_ThrowsException_WhenViaIsPresentAndCittaIsEmpty() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("");
        request.setVia("Via");

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "Se viene inserita la città, deve essere inserita anche la via, e viceversa.");
    }

    @Test
    void validateRequest_ThrowsException_WhenOnlyCittaIsPresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("Città");
        request.setVia("");

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "Se viene inserita la città, deve essere inserita anche la via, e viceversa.");
    }

    @Test
    void validateRequest_ThrowsException_WhenOnlyViaIsPresent() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setRepeatPassword("password");
        request.setProvincia(Provincia.BOLOGNA);
        request.setCitta("");
        request.setVia("Via");

        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request), "Se viene inserita la città, deve essere inserita anche la via, e viceversa.");
    }
}