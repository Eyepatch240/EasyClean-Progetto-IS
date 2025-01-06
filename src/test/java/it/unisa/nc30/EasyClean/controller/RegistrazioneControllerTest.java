package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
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
    private RegistrazioneServiceImpl service;

    @InjectMocks
    private RegistrazioneController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void registrazioneWithValidRequest() throws Exception {
        UtenteFormRequest request = new UtenteFormRequest();
        doNothing().when(service).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(content().string("Utente registrato con successo"));
    }

    @Test
    void registrazioneWithInvalidRequest() throws Exception {
        doThrow(new IllegalArgumentException("Invalid data")).when(service).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Dati della richiesta non validi: Invalid data"));
    }

    @Test
    void registrazioneWithUnexpectedError() throws Exception {
        doThrow(new RuntimeException("Unexpected error")).when(service).registrazioneUtente(any(UtenteFormRequest.class));

        mockMvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Si è verificato un errore durante la registrazione: Unexpected error"));
    }
}