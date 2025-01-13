package it.unisa.nc30.EasyClean.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.exception.UserAlreadyRegisteredException;
import it.unisa.nc30.EasyClean.model.Provincia;
import it.unisa.nc30.EasyClean.service.RegistrazioneService;
import it.unisa.nc30.EasyClean.service.RegistrazioneServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RegistrazioneControllerTest {
    private MockMvc mockMvc;

    @Mock
    private RegistrazioneService registrazioneService;

    @InjectMocks
    private RegistrazioneController registrazioneController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(registrazioneController).build();
    }

    @Test
    void registrazione_Success() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        request.setRepeatPassword("Password1!");
        request.setProvincia(Provincia.BOLOGNA);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonRequest = objectMapper.writeValueAsString(request);

        doNothing().when(registrazioneService).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(content().string("Utente registrato con successo"));
    }

    @Test
    void registrazione_InvalidData() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome1");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        request.setRepeatPassword("Password1!");
        request.setProvincia(Provincia.BOLOGNA);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonRequest = objectMapper.writeValueAsString(request);

        doThrow(new IllegalArgumentException("Il nome non può contenere numeri o caratteri speciali")).when(registrazioneService).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Dati della richiesta non validi: Il nome non può contenere numeri o caratteri speciali"));
    }

    @Test
    void registrazione_UserAlreadyRegistered() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        request.setRepeatPassword("Password1!");
        request.setProvincia(Provincia.BOLOGNA);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonRequest = objectMapper.writeValueAsString(request);
        doThrow(new UserAlreadyRegisteredException("Utente già registrato")).when(registrazioneService).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isConflict())
                .andExpect(content().string("Utente già registrato: Utente già registrato"));
    }

    @Test
    void registrazione_PasswordMismatch() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        request.setRepeatPassword("Password2!");
        request.setProvincia(Provincia.BOLOGNA);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonRequest = objectMapper.writeValueAsString(request);

        doThrow(new IllegalArgumentException("Le password non corrispondono")).when(registrazioneService).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Dati della richiesta non validi: Le password non corrispondono"));
    }

    @Test
    void registrazione_MethodArgumentNotValidException() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("123"); // Nome vuoto per causare un errore di validazione
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        request.setRepeatPassword("Password1!");
        request.setProvincia(Provincia.BOLOGNA);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Dati della richiesta non validi: Il nome non può contenere numeri o caratteri speciali"));
    }

    @Test
    void registrazione_InternalServerError() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setNome("Nome");
        request.setCognome("Cognome");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        request.setRepeatPassword("Password1!");
        request.setProvincia(Provincia.BOLOGNA);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonRequest = objectMapper.writeValueAsString(request);

        doThrow(new RuntimeException("Errore interno del server")).when(registrazioneService).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Si è verificato un errore durante la registrazione: Errore interno del server"));
    }
}