package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.repo.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtenteServiceImplTest {

    @Mock
    private UtenteRepository utenteRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UtenteServiceImpl utenteService;

    private Utente utenteSample;

    @BeforeEach
    void setUp() {
        utenteSample = new Utente();
        utenteSample.setId(1L);
        utenteSample.setNome("Mario");
        utenteSample.setCognome("Rossi");
        utenteSample.setEmail("test@example.com");
        utenteSample.setPassword("PlainPassword");
    }

    @Test
    void testCreateUtente_Success() {
        when(utenteRepository.save(any(Utente.class))).thenReturn(utenteSample);
        utenteService.createUtente(utenteSample);
        verify(utenteRepository, times(1)).save(utenteSample);
    }

    @Test
    void testGetUtenteById_Found() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(utenteSample));
        Utente found = utenteService.getUtenteById(1L);
        assertNotNull(found, "Utente should be found");
        assertEquals("Mario", found.getNome());
        verify(utenteRepository, times(1)).findById(1L);
    }

    @Test
    void testGetUtenteById_NotFound() {
        when(utenteRepository.findById(2L)).thenReturn(Optional.empty());
        Utente found = utenteService.getUtenteById(2L);
        assertNull(found, "Should return null if not found");
        verify(utenteRepository, times(1)).findById(2L);
    }

    @Test
    void testExistsById_Exists() throws EntityNotFoundException {
        when(utenteRepository.existsById(1L)).thenReturn(true);
        utenteService.existsById(1L);
        verify(utenteRepository, times(1)).existsById(1L);
    }

    @Test
    void testExistsById_NotExists() {
        when(utenteRepository.existsById(99L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () ->
                utenteService.existsById(99L));
        verify(utenteRepository, times(1)).existsById(99L);
    }

    @Test
    void testGetUtenteByEmail_Found() {
        when(utenteRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(utenteSample));
        Optional<Utente> found = utenteService.getUtenteByEmail("test@example.com");
        assertTrue(found.isPresent(), "Should find user by email");
        assertEquals("test@example.com", found.get().getEmail());
        verify(utenteRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    void testGetUtenteByEmail_NotFound() {
        when(utenteRepository.findByEmail("test2@example.com"))
                .thenReturn(Optional.empty());
        Optional<Utente> found = utenteService.getUtenteByEmail("test2@example.com");
        assertFalse(found.isPresent(), "Should not find user by email");
        verify(utenteRepository, times(1)).findByEmail("test2@example.com");
    }

    @Test
    void testGetAllUtenti() {
        when(utenteRepository.findAll()).thenReturn(List.of(utenteSample));
        List<Utente> allUsers = utenteService.getAllUtenti();
        assertEquals(1, allUsers.size());
        assertEquals("Mario", allUsers.get(0).getNome());
        verify(utenteRepository, times(1)).findAll();
    }

    @Test
    void testGetAllUtenteSummaries() {
        when(utenteRepository.findAllUtenteSummaries()).thenReturn(Collections.emptyList());
        var summaries = utenteService.getAllUtenteSummaries();
        assertNotNull(summaries);
        assertTrue(summaries.isEmpty(), "Expected an empty list");
        verify(utenteRepository, times(1)).findAllUtenteSummaries();
    }

    @Test
    void testUpdateUtente_Success() {
        Utente userToUpdate = new Utente();
        userToUpdate.setId(1L);
        userToUpdate.setNome("Updated");
        userToUpdate.setCognome("Rossi");
        userToUpdate.setEmail("test@example.com");
        userToUpdate.setPassword("NewPassword");

        when(utenteRepository.findById(1L)).thenReturn(Optional.of(utenteSample));

        utenteService.updateUtente(userToUpdate);

        verify(utenteRepository, times(1)).save(any(Utente.class));
    }

    @Test
    void testUpdateUtente_NotFound() {
        Utente userToUpdate = new Utente();
        userToUpdate.setId(999L);
        userToUpdate.setNome("NoOne");
        when(utenteRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () ->
                utenteService.updateUtente(userToUpdate));
    }

    @Test
    void testUpdateUtente_NullUserThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                utenteService.updateUtente(null));
    }

    @Test
    void testDeleteUtente() {
        doNothing().when(utenteRepository).deleteById(1L);
        utenteService.deleteUtente(1L);
        verify(utenteRepository, times(1)).deleteById(1L);
    }
}