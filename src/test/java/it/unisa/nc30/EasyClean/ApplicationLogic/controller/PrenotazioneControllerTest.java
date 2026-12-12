package it.unisa.nc30.EasyClean.ApplicationLogic.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PaymentResponse;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.PaymentAdapter;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.PrenotazioneService;
import it.unisa.nc30.EasyClean.StorageLogic.model.Cadenza;
import it.unisa.nc30.EasyClean.StorageLogic.model.Pagamento;
import it.unisa.nc30.EasyClean.StorageLogic.model.Prenotazione;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PrenotazioneControllerTest {

    @Mock
    private PrenotazioneService prenotazioneService;

    @Mock
    private PaymentAdapter paymentAdapter;

    @InjectMocks
    private PrenotazioneController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper().findAndRegisterModules();
    }

    @Test
    void creaPrenotazione_OneTimePaymentSuccess() throws Exception {
        Prenotazione prenotazione = Prenotazione.builder().id(1L).cadenza(Cadenza.UNA_TANTUM).build();
        PaymentResponse paymentResponse = PaymentResponse.builder()
                .status("success")
                .paymentId("cs_test_1")
                .checkoutUrl("https://checkout.stripe.com/cs_test_1")
                .build();

        when(prenotazioneService.creazionePrenotazione(any(PrenotazioneRequest.class))).thenReturn(prenotazione);
        when(paymentAdapter.createOneTimePayment(prenotazione)).thenReturn(paymentResponse);

        mockMvc.perform(post("/prenotazione")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.paymentId").value("cs_test_1"));

        verify(paymentAdapter, times(1)).createOneTimePayment(prenotazione);
    }

    @Test
    void creaPrenotazione_SubscriptionSuccess() throws Exception {
        Prenotazione prenotazione = Prenotazione.builder().id(2L).cadenza(Cadenza.MENSILE).build();
        PaymentResponse paymentResponse = PaymentResponse.builder()
                .status("success")
                .paymentId("sub_test_1")
                .build();

        when(prenotazioneService.creazionePrenotazione(any(PrenotazioneRequest.class))).thenReturn(prenotazione);
        when(paymentAdapter.createSubscription(prenotazione)).thenReturn(paymentResponse);

        mockMvc.perform(post("/prenotazione")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value("sub_test_1"));

        verify(paymentAdapter, times(1)).createSubscription(prenotazione);
    }

    @Test
    void creaPrenotazione_WhenPaymentFails_DeletesBooking() throws Exception {
        Prenotazione prenotazione = Prenotazione.builder().id(1L).cadenza(Cadenza.UNA_TANTUM).build();
        PaymentException paymentException = mock(PaymentException.class);
        when(paymentException.getMessage()).thenReturn("pagamento rifiutato");

        when(prenotazioneService.creazionePrenotazione(any(PrenotazioneRequest.class))).thenReturn(prenotazione);
        when(paymentAdapter.createOneTimePayment(prenotazione)).thenThrow(paymentException);

        mockMvc.perform(post("/prenotazione")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Failed to create one-time payment: pagamento rifiutato"));

        verify(prenotazioneService, times(1)).deletePrenotazione(1L);
    }

    @Test
    void visualizzaPrenotazioniUtente() throws Exception {
        PrenotazioneRequest prenotazioneRequest = new PrenotazioneRequest();
        prenotazioneRequest.setId(1L);
        when(prenotazioneService.getAllPrenotazioniByUser()).thenReturn(List.of(prenotazioneRequest));

        mockMvc.perform(get("/prenotazione"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void visualizzaDatiPrenotazione() throws Exception {
        Prenotazione prenotazione = Prenotazione.builder()
                .id(5L)
                .durata(2)
                .cadenza(Cadenza.UNA_TANTUM)
                .build();
        when(prenotazioneService.getPrenotazione(5L)).thenReturn(prenotazione);

        mockMvc.perform(get("/prenotazione/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.durata").value(2));
    }

    @Test
    void visualizzaDatiPrenotazione_NotFound() throws Exception {
        when(prenotazioneService.getPrenotazione(5L))
                .thenThrow(new EntityNotFoundException("Prenotazione con ID 5 non trovata"));

        mockMvc.perform(get("/prenotazione/5"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Prenotazione con ID 5 non trovata"));
    }

    @Test
    void modificaPrenotazione() throws Exception {
        PrenotazioneRequest request = new PrenotazioneRequest();
        request.setId(1L);
        request.setDurata(3);

        mockMvc.perform(put("/prenotazione/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(prenotazioneService, times(1)).updatePrenotazione(eq(1L), any(PrenotazioneRequest.class));
    }

    @Test
    void annullaPrenotazione() throws Exception {
        Pagamento pagamento = new Pagamento();
        pagamento.setId(10L);
        when(paymentAdapter.getByPrenotazioneId(1L)).thenReturn(pagamento);

        mockMvc.perform(delete("/prenotazione/1"))
                .andExpect(status().isOk());

        verify(prenotazioneService, times(1)).cancelPrenotazione(1L);
        verify(paymentAdapter, times(1)).refundPayment(pagamento);
    }

    @Test
    void annullaPrenotazione_NotFound() throws Exception {
        doThrow(new EntityNotFoundException("Prenotazione non trovata"))
                .when(prenotazioneService).cancelPrenotazione(1L);

        mockMvc.perform(delete("/prenotazione/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Prenotazione non trovata"));
    }

    @Test
    void annullaPrenotazione_AccessDenied() throws Exception {
        doThrow(new AccessDeniedException("Operazione non consentita"))
                .when(prenotazioneService).cancelPrenotazione(1L);

        mockMvc.perform(delete("/prenotazione/1"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Operazione non consentita"));
    }

    @Test
    void visualizzaPrenotazioni_All() throws Exception {
        PrenotazioneRequest prenotazioneRequest = new PrenotazioneRequest();
        prenotazioneRequest.setId(9L);
        when(prenotazioneService.getAllPrenotazioni()).thenReturn(List.of(prenotazioneRequest));

        mockMvc.perform(get("/prenotazione/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9));
    }

    @Test
    void visualizzaSlots() throws Exception {
        LocalDateTime dataEOra = LocalDateTime.of(2026, 12, 20, 10, 0);
        Map<String, Object> payload = Map.of(
                "provincia", "Napoli",
                "dataEOra", dataEOra.toString(),
                "durata", 2
        );
        when(prenotazioneService.getAvailableDates("Napoli", dataEOra, 2))
                .thenReturn(List.of(true, false, true));

        mockMvc.perform(post("/prenotazione/getSlots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(true))
                .andExpect(jsonPath("$[1]").value(false))
                .andExpect(jsonPath("$[2]").value(true));
    }
}
