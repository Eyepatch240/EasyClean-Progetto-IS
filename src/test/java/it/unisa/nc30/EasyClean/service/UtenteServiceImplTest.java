package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.repo.UtenteRepository;
import org.junit.jupiter.api.AfterEach;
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


class UtenteServiceImplTest {

    @InjectMocks
    private UtenteServiceImpl utenteService;

    @Mock
    private UtenteRepository utenteRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createUtente() {
        Utente utente = new Utente();
        utenteService.createUtente(utente);
        verify(utenteRepository, times(1)).save(utente);
    }

    @Test
    void getUtenteById() {
        Utente utente = new Utente();
        when(utenteRepository.findById(any(Long.class))).thenReturn(Optional.of(utente));
        Utente found = utenteService.getUtenteById(1L);
        assertNotNull(found);
    }

    @Test
    void existsById() {
        when(utenteRepository.existsById(any(Long.class))).thenReturn(true);
        assertDoesNotThrow(() -> utenteService.existsById(1L));
    }

    @Test
    void getUtenteByEmail() {
        Utente utente = new Utente();
        when(utenteRepository.findByEmail(any(String.class))).thenReturn(Optional.of(utente));
        Optional<Utente> found = utenteService.getUtenteByEmail("test@example.com");
        assertTrue(found.isPresent());
    }

    @Test
    void getAllUtenti() {
        utenteService.getAllUtenti();
        verify(utenteRepository, times(1)).findAll();
    }

    @Test
    void getAllUtenteSummaries() {
        utenteService.getAllUtenteSummaries();
        verify(utenteRepository, times(1)).findAllUtenteSummaries();
    }

    @Test
    void updateUtente() {
        Utente utente = new Utente();
        utente.setId(1L);
        when(utenteRepository.findById(any(Long.class))).thenReturn(Optional.of(utente));
        utenteService.updateUtente(utente);
        verify(utenteRepository, times(1)).findById(1L);
    }

    @Test
    void deleteUtente() {
        utenteService.deleteUtente(1L);
        verify(utenteRepository, times(1)).deleteById(1L);
    }
}