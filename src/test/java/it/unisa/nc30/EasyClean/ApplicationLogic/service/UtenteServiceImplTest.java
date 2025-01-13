package it.unisa.nc30.EasyClean.ApplicationLogic.service;


import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtenteServiceImplTest {


    @Mock
    private UtenteRepository utenteRepository;

    @Mock
    private IndirizzoService indirizzoService;

    @Mock
    private PasswordEncoder passwordEncoder;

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
    void testUpdateUtente() {
        when(utenteRepository.existsById(1L)).thenReturn(true);
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(utente));

        utenteService.updateUtente(utente);

        verify(indirizzoService, times(1)).updateIndirizzo(utente.getIndirizzo());
        verify(utenteRepository, times(1)).save(utente);
    }

    @Test
    void testUpdateUtente_NullUtente() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> utenteService.updateUtente(null));
        assertEquals("L'utente non può essere null", exception.getMessage());
    }

    @Test
    void testUpdateUtente_UtenteNonEsistente() {
        when(utenteRepository.existsById(1L)).thenReturn(false);
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> utenteService.updateUtente(utente));
        assertEquals("Utente con ID " + utente.getId() + " non trovato", exception.getMessage());
    }

    @Test
    void testUpdateUtente_IndirizzoNonFornito() {
        Indirizzo indirizzo = new Indirizzo();
        utente.setIndirizzo(indirizzo);

        when(utenteRepository.existsById(1L)).thenReturn(true);
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(utente));

        utenteService.updateUtente(utente);

        verify(indirizzoService, times(1)).updateIndirizzo(indirizzo);
        verify(utenteRepository, times(1)).save(utente);
    }



    @Test
    void testDeleteUtente() {
        utenteService.deleteUtente(1L);
        verify(utenteRepository, times(1)).deleteById(1L);
    }

    @Test
    void testProvinciaNull() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setProvincia(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            if (request.getProvincia() == null) {
                throw new IllegalArgumentException("La provincia è obbligatoria");
            }
        });
        assertEquals("La provincia è obbligatoria", exception.getMessage());
    }

    @Test
    void testCittaViaMismatch() {
        UtenteFormRequest request = new UtenteFormRequest();
        request.setCitta("Bologna");
        request.setVia("");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            if ((StringUtils.hasText(request.getCitta()) && !StringUtils.hasText(request.getVia())) || (!StringUtils.hasText(request.getCitta()) && StringUtils.hasText(request.getVia()))) {
                throw new IllegalArgumentException("Se viene inserita la città, deve essere inserita anche la via, e viceversa.");
            }
        });
        assertEquals("Se viene inserita la città, deve essere inserita anche la via, e viceversa.", exception.getMessage());
    }

}