package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Dipendente;
import it.unisa.nc30.EasyClean.repo.DipendenteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    void updateDipendente() {
        Dipendente dipendente = new Dipendente();
        dipendente.setId(1L);
        when(dipendenteRepository.findById(any(Long.class))).thenReturn(Optional.of(dipendente));
        dipendenteService.updateDipendente(dipendente);
        verify(dipendenteRepository, times(1)).findById(1L);
    }

    @Test
    void deleteDipendente() {
        dipendenteService.deleteDipendente(1L);
        verify(dipendenteRepository, times(1)).deleteById(1L);
    }
}