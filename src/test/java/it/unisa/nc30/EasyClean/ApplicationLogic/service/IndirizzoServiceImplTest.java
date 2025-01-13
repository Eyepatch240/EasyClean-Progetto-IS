package it.unisa.nc30.EasyClean.ApplicationLogic.service;


import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import it.unisa.nc30.EasyClean.StorageLogic.model.Provincia;
import it.unisa.nc30.EasyClean.StorageLogic.repo.IndirizzoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IndirizzoServiceImplTest {


    @Mock
    private IndirizzoRepository indirizzoRepository;

    @InjectMocks
    private IndirizzoServiceImpl indirizzoService;

    private Indirizzo indirizzo;

    @BeforeEach
    void setUp() {
        indirizzo = new Indirizzo();
        indirizzo.setId(1L);
        indirizzo.setProvincia(Provincia.BOLOGNA);
        indirizzo.setCitta("Bologna");
        indirizzo.setVia("Via Roma");
    }

    @Test
    void createIndirizzo() {
        indirizzoService.createIndirizzo(indirizzo);
        verify(indirizzoRepository, times(1)).save(indirizzo);
    }

    @Test
    void createIndirizzo_Null() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> indirizzoService.createIndirizzo(null));
        assertEquals("L'indirizzo non può essere null", exception.getMessage());
    }

    @Test
    void getIndirizzoById() {
        when(indirizzoRepository.findById(1L)).thenReturn(Optional.of(indirizzo));
        Indirizzo found = indirizzoService.getIndirizzoById(1L);
        assertNotNull(found);
        assertEquals(indirizzo.getId(), found.getId());
    }

    @Test
    void getIndirizzoById_NonEsistente() {
        when(indirizzoRepository.findById(1L)).thenReturn(Optional.empty());
        Indirizzo found = indirizzoService.getIndirizzoById(1L);
        assertNull(found);
    }

    @Test
    void updateIndirizzo() {
        when(indirizzoRepository.findById(1L)).thenReturn(Optional.of(indirizzo));

        indirizzoService.updateIndirizzo(indirizzo);

        verify(indirizzoRepository, times(1)).save(indirizzo);
    }

    @Test
    void updateIndirizzo_NonEsistente() {
        when(indirizzoRepository.findById(1L)).thenReturn(Optional.empty());
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> indirizzoService.updateIndirizzo(indirizzo));
        assertEquals("Indirizzo con ID " + indirizzo.getId() + " non trovato", exception.getMessage());
    }


    @Test
    void updateIndirizzo_NullOrInvalidId() {
        Indirizzo indirizzoNull = null;
        IllegalArgumentException exceptionNull = assertThrows(IllegalArgumentException.class, () -> indirizzoService.updateIndirizzo(indirizzoNull));
        assertEquals("L'indirizzo o l'ID dell'indirizzo non può essere null o minore o uguale a zero", exceptionNull.getMessage());

        Indirizzo indirizzoInvalidId = new Indirizzo();
        indirizzoInvalidId.setId(0L);
        IllegalArgumentException exceptionInvalidId = assertThrows(IllegalArgumentException.class, () -> indirizzoService.updateIndirizzo(indirizzoInvalidId));
        assertEquals("L'indirizzo o l'ID dell'indirizzo non può essere null o minore o uguale a zero", exceptionInvalidId.getMessage());
    }

    @Test
    void deleteIndirizzo() {
        indirizzoService.deleteIndirizzo(1L);
        verify(indirizzoRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteIndirizzo_NonEsistente() {
        doNothing().when(indirizzoRepository).deleteById(1L);
        indirizzoService.deleteIndirizzo(1L);
        verify(indirizzoRepository, times(1)).deleteById(1L);
    }
}