package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.StorageLogic.model.Dipendente;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interfaccia che definisce i servizi relativi alla gestione dei dipendenti.
 * Fornisce metodi per la creazione, lettura, aggiornamento e cancellazione dei dipendenti,
 * nonché per la ricerca di dipendenti disponibili in base a determinati criteri.
 */
public interface DipendenteService {

    /**
     * Crea un nuovo dipendente nel sistema.
     *
     * @param dipendente Il dipendente da creare.
     */
    void createDipendente(Dipendente dipendente);

    /**
     * Recupera un dipendente dal sistema utilizzando il suo ID.
     *
     * @param id L'ID del dipendente da recuperare.
     * @return Il dipendente corrispondente all'ID specificato.
     */
    Dipendente getDipendenteById(long id);

    /**
     * Recupera un dipendente dal sistema utilizzando la sua email.
     *
     * @param email L'email del dipendente da recuperare.
     * @return Un oggetto Optional contenente il dipendente se trovato, altrimenti vuoto.
     */
    Optional<Dipendente> getDipendenteByEmail(String email);

    /**
     * Recupera una lista di dipendenti disponibili in una determinata provincia,
     * in un dato momento e per una specifica durata.
     *
     * @param provincia La provincia in cui cercare i dipendenti disponibili.
     * @param dataEOra  La data e l'ora in cui i dipendenti devono essere disponibili.
     * @param durata    La durata per cui i dipendenti devono essere disponibili.
     * @return Una lista di dipendenti disponibili che soddisfano i criteri specificati.
     */
    List<Dipendente> getAvailableDipendenti(String provincia, LocalDateTime dataEOra, int durata);

    /**
     * Aggiorna le informazioni di un dipendente esistente nel sistema.
     * Questo metodo è transazionale, garantendo che l'operazione venga eseguita in modo atomico.
     *
     * @param dipendente Il dipendente con le informazioni aggiornate.
     */
    @Transactional
    void updateDipendente(Dipendente dipendente);

    /**
     * Elimina un dipendente dal sistema utilizzando il suo ID.
     *
     * @param id L'ID del dipendente da eliminare.
     */
    void deleteDipendente(long id);
}
