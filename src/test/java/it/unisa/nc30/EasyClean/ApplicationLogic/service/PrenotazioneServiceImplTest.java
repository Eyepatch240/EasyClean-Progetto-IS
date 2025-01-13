package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.StorageLogic.model.*;
import it.unisa.nc30.EasyClean.StorageLogic.repo.PrenotazioneRepository;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;


@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PrenotazioneServiceImplTest {

    @Mock
    private PrenotazioneRepository repo;
    @Mock
    private UtenteService utenteService;
    @Mock
    private IndirizzoService indirizzoService;
    @Mock
    private DipendenteService dipendenteService;

    @InjectMocks
    private PrenotazioneServiceImpl prenotazioneService;

    private PrenotazioneRequest prenotazioneRequest;
    private Prenotazione prenotazione;
    private Utente utente;
    private Indirizzo indirizzo;
    private Dipendente dipendente;

    @BeforeEach
    void setUp() {
        prenotazioneRequest = new PrenotazioneRequest();
        prenotazioneRequest.setId(1L);
        prenotazioneRequest.setDataEOra(LocalDateTime.now().plusDays(1));
        prenotazioneRequest.setDurata(2);
        prenotazioneRequest.setCadenza(Cadenza.UNA_TANTUM);
        prenotazioneRequest.setProdotti(true);
        prenotazioneRequest.setIndirizzo(Indirizzo.builder().via("Via Roma").citta("Napoli").provincia(Provincia.BOLOGNA).build());

        prenotazione = new Prenotazione();
        prenotazione.setId(1L);
        prenotazione.setDataEOra(LocalDateTime.now().plusDays(1));
        prenotazione.setDurata(2);
        prenotazione.setCadenza(Cadenza.UNA_TANTUM);
        prenotazione.setProdotti(true);
        prenotazione.setIndirizzo(Indirizzo.builder().via("Via Roma").citta("Napoli").provincia(Provincia.BOLOGNA).build());
        prenotazione.setStato(Stato.IN_ATTESA);
        prenotazione.setCosto(BigDecimal.TEN);

        utente = new Utente();
        utente.setId(1L);
        utente.setIndirizzo(Indirizzo.builder().via("Via Roma").citta("Napoli").provincia(Provincia.BOLOGNA).build());
        utente.setPrenotazioni(new ArrayList<>()); // Inizializza la lista delle prenotazioni

        prenotazione.setUtente(utente); // Assicura che l'utente non sia null

        indirizzo = Indirizzo.builder().via("Via Roma").citta("Napoli").provincia(Provincia.BOLOGNA).build();

        dipendente = new Dipendente();
        dipendente.setId(1L);
        dipendente.setPrenotazioni(new ArrayList<>()); // Inizializza la lista delle prenotazioni

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(userPrincipal.getUserID()).thenReturn(1L);
        when(userPrincipal.getUtente()).thenReturn(utente); // Assicura che getUtente() non restituisca null
    }

    @Test
    void creazionePrenotazione() {
        when(utenteService.getUtenteById(anyLong())).thenReturn(utente);
        when(dipendenteService.getAvailableDipendenti(anyString(), any(LocalDateTime.class), anyInt())).thenReturn(Collections.singletonList(dipendente));
        when(repo.save(any(Prenotazione.class))).thenReturn(prenotazione);

        Prenotazione result = prenotazioneService.creazionePrenotazione(prenotazioneRequest);

        assertNotNull(result);
        assertEquals(Stato.IN_ATTESA, result.getStato());
        verify(repo, times(1)).save(any(Prenotazione.class));
    }

    @Test
    void creazionePrenotazione_noDipendentiDisponibili() {
        when(utenteService.getUtenteById(anyLong())).thenReturn(utente);
        when(dipendenteService.getAvailableDipendenti(anyString(), any(LocalDateTime.class), anyInt())).thenReturn(Collections.emptyList());

        assertThrows(IllegalStateException.class, () -> prenotazioneService.creazionePrenotazione(prenotazioneRequest));
    }

    @Test
    void getAllPrenotazioniByUser() {
        when(repo.findAllByUtenteId(anyLong())).thenReturn(Collections.singletonList(prenotazione));

        List<PrenotazioneRequest> result = prenotazioneService.getAllPrenotazioniByUser();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(repo, times(1)).findAllByUtenteId(anyLong());
    }

    @Test
    void getPrenotazione() throws AccessDeniedException {
        prenotazione.setDataEOra(LocalDateTime.now().plusDays(2)); // Imposta una data futura per evitare l'eccezione
        when(repo.findById(anyLong())).thenReturn(Optional.of(prenotazione));

        Prenotazione result = prenotazioneService.getPrenotazione(1L);

        assertNotNull(result);
        assertEquals(prenotazione.getId(), result.getId());
        verify(repo, times(1)).findById(anyLong());
    }

    @Test
    void getPrenotazione_notFound() {
        when(repo.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> prenotazioneService.getPrenotazione(1L));
    }

    @Test
    void updatePrenotazione() throws AccessDeniedException {
        prenotazione.setDataEOra(LocalDateTime.now().plusDays(2)); // Imposta una data futura per evitare l'eccezione
        when(repo.findById(anyLong())).thenReturn(Optional.of(prenotazione));
        when(dipendenteService.getAvailableDipendenti(anyString(), any(LocalDateTime.class), anyInt())).thenReturn(Collections.singletonList(dipendente));

        prenotazioneService.updatePrenotazione(1L, prenotazioneRequest);

        verify(repo, times(1)).save(any(Prenotazione.class));
    }

    @Test
    void updatePrenotazione_notFound() {
        when(repo.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> prenotazioneService.updatePrenotazione(1L, prenotazioneRequest));
    }

    @Test
    void cancelPrenotazione() throws AccessDeniedException {
        prenotazione.setDataEOra(LocalDateTime.now().plusDays(2)); // Imposta una data futura per evitare l'eccezione
        when(repo.findById(anyLong())).thenReturn(Optional.of(prenotazione));

        prenotazioneService.cancelPrenotazione(1L);

        assertEquals(Stato.ANNULLATA, prenotazione.getStato());
        verify(repo, times(1)).save(any(Prenotazione.class));
    }

    @Test
    void cancelPrenotazione_notFound() {
        when(repo.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> prenotazioneService.cancelPrenotazione(1L));
    }

    @Test
    void cancelPrenotazione_accessDenied() {
        prenotazione.setDataEOra(LocalDateTime.now().minusDays(1)); // Imposta una data passata per generare l'eccezione
        when(repo.findById(anyLong())).thenReturn(Optional.of(prenotazione));

        assertThrows(AccessDeniedException.class, () -> prenotazioneService.cancelPrenotazione(1L));
    }

    @Test
    void deletePrenotazione() {
        prenotazioneService.deletePrenotazione(1L);

        verify(repo, times(1)).deleteById(anyLong());
    }

    @Test
    void createRecurrence() {
        prenotazione.setUtente(utente); // Assicurati che l'utente non sia null
        when(dipendenteService.getAvailableDipendenti(anyString(), any(LocalDateTime.class), anyInt())).thenReturn(Collections.singletonList(dipendente));
        when(utenteService.getUtenteById(anyLong())).thenReturn(utente);

        int result = prenotazioneService.createRecurrence(prenotazione);

        assertTrue(result >= 0);
        verify(repo, times(1)).save(any(Prenotazione.class));
    }

    @Test
    void statusUpdaterScheduled() {
        prenotazioneService.statusUpdaterScheduled();

        verify(repo, times(1)).findByDataEOraPlusDurataBetween(any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void mapToPrenotazione() {
        Prenotazione result = prenotazioneService.mapToPrenotazione(prenotazioneRequest);

        assertNotNull(result);
        assertEquals(prenotazioneRequest.getId(), result.getId());
        assertEquals(prenotazioneRequest.getDataEOra(), result.getDataEOra());
        assertEquals(prenotazioneRequest.getDurata(), result.getDurata());
        assertEquals(prenotazioneRequest.getCadenza(), result.getCadenza());
        assertEquals(prenotazioneRequest.getStato(), result.getStato());
        assertEquals(prenotazioneRequest.getProdotti(), result.getProdotti());
        assertEquals(prenotazioneRequest.getIndirizzo(), result.getIndirizzo());
    }

    @Test
    void mapToPrenotazioneRequest() {
        PrenotazioneRequest result = prenotazioneService.mapToPrenotazioneRequest(prenotazione);

        assertNotNull(result);
        assertEquals(prenotazione.getId(), result.getId());
        assertEquals(prenotazione.getDataEOra(), result.getDataEOra());
        assertEquals(prenotazione.getDurata(), result.getDurata());
        assertEquals(prenotazione.getCadenza(), result.getCadenza());
        assertEquals(prenotazione.getStato(), result.getStato());
        assertEquals(prenotazione.getProdotti(), result.getProdotti());
        assertEquals(prenotazione.getIndirizzo(), result.getIndirizzo());
    }

    @Test
    void mapToPrenotazioneRequestList() {
        List<Prenotazione> prenotazioni = Collections.singletonList(prenotazione);
        List<PrenotazioneRequest> result = prenotazioneService.mapToPrenotazioneRequest(prenotazioni);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(prenotazione.getId(), result.get(0).getId());
    }

    @Test
    void statusUpdaterScheduled_callsStatusUpdater() {
        PrenotazioneServiceImpl spyService = spy(prenotazioneService);
        doNothing().when(spyService).statusUpdater(false);

        spyService.statusUpdaterScheduled();

        verify(spyService, times(1)).statusUpdater(false);
    }

    @Test
    void statusUpdater_forceFalse() {
        prenotazione.setStato(Stato.IN_ATTESA);
        when(repo.findByDataEOraPlusDurataBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.singleton(prenotazione));

        prenotazioneService.statusUpdater(false);

        verify(repo, times(1)).findByDataEOraPlusDurataBetween(any(LocalDateTime.class), any(LocalDateTime.class));
        verify(repo, times(1)).save(prenotazione);
        assertEquals(Stato.IN_CORSO, prenotazione.getStato());
    }

    @Test
    void statusUpdater_forceTrue() {
        prenotazione.setStato(Stato.IN_ATTESA);
        when(repo.findByDataEOraPlusDurataBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.singleton(prenotazione));

        prenotazioneService.statusUpdater(true);

        verify(repo, times(1)).findByDataEOraPlusDurataBetween(any(LocalDateTime.class), any(LocalDateTime.class));
        verify(repo, times(1)).save(prenotazione);
        assertEquals(Stato.IN_CORSO, prenotazione.getStato());
    }

    @Test
    void statusUpdater_inCorsoToConcluse() {
        prenotazione.setStato(Stato.IN_CORSO);
        when(repo.findByDataEOraPlusDurataBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.singleton(prenotazione));

        prenotazioneService.statusUpdater(false);

        verify(repo, times(1)).findByDataEOraPlusDurataBetween(any(LocalDateTime.class), any(LocalDateTime.class));
        assertEquals(Stato.CONCLUSA, prenotazione.getStato());
    }

    @Test
    void getAvailableDates_validProvinciaAndDate() {
        when(repo.findAvailableSlots(anyString(), any(LocalDateTime.class), anyInt())).thenReturn(1);

        List<Boolean> result = prenotazioneService.getAvailableDates("Napoli", LocalDateTime.now(), 2);

        assertNotNull(result);
        assertEquals(11, result.size());
        assertTrue(result.stream().allMatch(Boolean::booleanValue));
    }

    @Test
    void getAvailableDates_validProvinciaAndInvalidDate() {
        when(repo.findAvailableSlots(anyString(), any(LocalDateTime.class), anyInt())).thenReturn(0);

        List<Boolean> result = prenotazioneService.getAvailableDates("Napoli", LocalDateTime.now(), 2);

        assertNotNull(result);
        assertEquals(11, result.size());
        assertTrue(result.stream().noneMatch(Boolean::booleanValue));
    }

    @Test
    void getAvailableDates_invalidProvincia() {
        when(repo.findAvailableSlots(anyString(), any(LocalDateTime.class), anyInt())).thenReturn(0);

        List<Boolean> result = prenotazioneService.getAvailableDates("InvalidProvincia", LocalDateTime.now(), 2);

        assertNotNull(result);
        assertEquals(11, result.size());
        assertTrue(result.stream().noneMatch(Boolean::booleanValue));
    }
}