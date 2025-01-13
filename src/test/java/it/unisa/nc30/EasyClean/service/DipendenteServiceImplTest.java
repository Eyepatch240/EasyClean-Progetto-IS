package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Dipendente;
import it.unisa.nc30.EasyClean.model.Provincia;
import it.unisa.nc30.EasyClean.repo.DipendenteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

class DipendenteServiceImplTest {

    @InjectMocks
    private DipendenteServiceImpl dipendenteService;

    @Mock
    private DipendenteRepository dipendenteRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createDipendente() {
        Dipendente dipendente = new Dipendente();
        dipendenteService.createDipendente(dipendente);
        verify(dipendenteRepository, times(1)).save(dipendente);
    }

    @Test
    void getDipendenteById() {
        Dipendente dipendente = new Dipendente();
        when(dipendenteRepository.findById(any(Long.class))).thenReturn(Optional.of(dipendente));
        Dipendente found = dipendenteService.getDipendenteById(1L);
        assertNotNull(found);
    }

    @Test
    void getDipendenteByEmail() {
        Dipendente dipendente = new Dipendente();
        when(dipendenteRepository.findByEmail(any(String.class))).thenReturn(Optional.of(dipendente));
        Optional<Dipendente> found = dipendenteService.getDipendenteByEmail("test@example.com");
        assertTrue(found.isPresent());
    }

    @Test
    void getAvailableDipendenti_Success() {
        LocalDateTime dataEOra = LocalDateTime.now();
        int durata = 2;

        List<Dipendente> dipendenti = List.of(new Dipendente());
        when(dipendenteRepository.findAvailableDipendenti(Provincia.BOLOGNA.toString(), dataEOra, durata)).thenReturn(dipendenti);

        List<Dipendente> result = dipendenteService.getAvailableDipendenti(Provincia.BOLOGNA.toString(), dataEOra, durata);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(dipendenti, result);
    }

    @Test
    void updateDipendente() {
        Dipendente dipendente = new Dipendente();
        dipendente.setId(1L);
        when(dipendenteRepository.findById(any(Long.class))).thenReturn(Optional.of(dipendente));
        dipendenteService.updateDipendente(dipendente);
        verify(dipendenteRepository, times(1)).findById(1L);
    }

    @Test
    void updateDipendente_Success() {
        Dipendente dipendente = new Dipendente();
        dipendente.setId(1L);
        dipendente.setNome("Nome");
        dipendente.setCognome("Cognome");
        dipendente.setEmail("email@example.com");

        when(dipendenteRepository.findById(dipendente.getId())).thenReturn(Optional.of(dipendente));

        dipendenteService.updateDipendente(dipendente);

        verify(dipendenteRepository, times(1)).save(dipendente);
    }

    @Test
    void updateDipendente_ThrowsException_WhenDipendenteIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            dipendenteService.updateDipendente(null);
        });

        assertEquals("Il dipendente o l'ID del dipendente non può essere null", exception.getMessage());
    }

    @Test
    void updateDipendente_ThrowsException_WhenDipendenteIdIsZero() {
        Dipendente dipendente = new Dipendente();
        dipendente.setId(0);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            dipendenteService.updateDipendente(dipendente);
        });

        assertEquals("Il dipendente o l'ID del dipendente non può essere null", exception.getMessage());
    }

    @Test
    void updateDipendente_ThrowsException_WhenDipendenteNotFound() {
        Dipendente dipendente = new Dipendente();
        dipendente.setId(1L);

        when(dipendenteRepository.findById(dipendente.getId())).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            dipendenteService.updateDipendente(dipendente);
        });

        assertEquals("Utente con ID " + dipendente.getId() + " non trovato", exception.getMessage());
    }

    @Test
    void deleteDipendente() {
        dipendenteService.deleteDipendente(1L);
        verify(dipendenteRepository, times(1)).deleteById(1L);
    }
}