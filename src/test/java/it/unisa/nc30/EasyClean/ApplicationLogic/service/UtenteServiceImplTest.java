package it.unisa.nc30.EasyClean.ApplicationLogic.service;


import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtenteServiceImplTest {


    @Mock
    private UtenteRepository utenteRepository;

    @Mock
    private IndirizzoService indirizzoService;

    @InjectMocks
    private UtenteServiceImpl utenteService;

    private Utente utente;

    @BeforeEach
    void setUp() {
        utente = new Utente();
        utente.setId(1L);
        utente.setNome("Mario");
        utente.setCognome("Rossi");
        utente.setEmail("mario.rossi@example.com");
        utente.setPassword("password");
        utente.setCellulare("1234567890");
        utente.setIndirizzo(new Indirizzo());
    }

    @Test
    void testCreateUtente() {
        utenteService.createUtente(utente);
        verify(utenteRepository, times(1)).save(utente);
    }

    @Test
    void testGetUtenteById() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(utente));
        Utente found = utenteService.getUtenteById(1L);
        assertNotNull(found);
        assertEquals(utente.getId(), found.getId());
    }

    @Test
    void testGetUtenteById_NonEsistente() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.empty());
        assertNull(utenteService.getUtenteById(1L));
    }

    @Test
    void testExistsById_UtenteNonEsistente() {
        when(utenteRepository.existsById(1L)).thenReturn(false);
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> utenteService.existsById(1L));
        assertEquals("Nessun utente con l'id 1 trovato.", exception.getMessage());
    }

    @Test
    void testExistsById() {
        when(utenteRepository.existsById(1L)).thenReturn(true);
        assertDoesNotThrow(() -> utenteService.existsById(1L));
    }

    @Test
    void testGetUtenteByEmail() {
        when(utenteRepository.findByEmail("mario.rossi@example.com")).thenReturn(Optional.of(utente));
        Optional<Utente> found = utenteService.getUtenteByEmail("mario.rossi@example.com");
        assertTrue(found.isPresent());
        assertEquals(utente.getEmail(), found.get().getEmail());
    }

    @Test
    void testGetAllUtenti() {
        utenteService.getAllUtenti();
        verify(utenteRepository, times(1)).findAll();
    }

    @Test
    void testGetAllUtenteSummaries() {
        utenteService.getAllUtenteSummaries();
        verify(utenteRepository, times(1)).findAllUtenteSummaries();
    }

    @Test
    void testUpdateUtente_AggiornaSoloCampiValorizzati() {
        Utente existing = new Utente();
        existing.setId(1L);
        existing.setNome("Mario");
        existing.setCognome("Rossi");
        existing.setEmail("mario.rossi@example.com");
        existing.setPassword("oldPassword");
        existing.setCellulare("3333333333");

        Utente update = new Utente();
        update.setId(1L);
        update.setNome("Luigi");
        update.setCognome("   ");
        update.setPassword("");
        update.setCellulare(null);

        when(utenteRepository.findById(1L)).thenReturn(Optional.of(existing));

        utenteService.updateUtente(update);

        assertEquals("Luigi", existing.getNome());
        assertEquals("Rossi", existing.getCognome());
        assertEquals("oldPassword", existing.getPassword());
        assertEquals("3333333333", existing.getCellulare());
        assertEquals("mario.rossi@example.com", existing.getEmail());
        verify(utenteRepository, times(1)).save(existing);
    }

    @Test
    void testUpdateUtente_AggiornaIndirizzo() {
        Indirizzo indirizzo = new Indirizzo();
        indirizzo.setId(2L);
        utente.setIndirizzo(indirizzo);

        when(utenteRepository.findById(1L)).thenReturn(Optional.of(utente));

        utenteService.updateUtente(utente);

        verify(indirizzoService, times(1)).updateIndirizzo(indirizzo);
        verify(utenteRepository, times(1)).save(utente);
    }

    @Test
    void testUpdateUtente_UtenteNonEsistente_NonSalva() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> utenteService.updateUtente(utente));

        verify(utenteRepository, never()).save(any(Utente.class));
        verifyNoInteractions(indirizzoService);
    }

    @Test
    void testUpdateUtente_NullUtente() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> utenteService.updateUtente(null));
        assertEquals("L'utente non può essere null", exception.getMessage());
    }

    @Test
    void testUpdateUtente_IdNonValido() {
        Utente senzaId = new Utente();
        senzaId.setId(0L);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> utenteService.updateUtente(senzaId));
        assertEquals("L'utente non può essere null", exception.getMessage());
    }

    @Test
    void testDeleteUtente() {
        utenteService.deleteUtente(1L);
        verify(utenteRepository, times(1)).deleteById(1L);
    }

}
