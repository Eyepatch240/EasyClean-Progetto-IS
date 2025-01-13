package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.exception.PaymentException;
import it.unisa.nc30.EasyClean.StorageLogic.model.Prenotazione;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;

public interface PrenotazioneService {

    /**
     * Crea una nuova prenotazione.
     * TODO:  da cambiare
     *
     * @param prenotazioneRequest l'oggetto contenente i dettagli della prenotazione da creare
     * @return
     */
    Prenotazione creazionePrenotazione(PrenotazioneRequest prenotazioneRequest) throws PaymentException;

    int createRecurrence(Prenotazione prenotazione);

    /**
     * Recupera tutte le prenotazioni dell'utente loggato.
     *
     * @return una lista di oggetti PrenotazioneRequest contenenti i dettagli delle prenotazioni dell'utente
     */
    List<PrenotazioneRequest> getAllPrenotazioniByUser();

    /**
     * Recupera una prenotazione specifica per ID.
     *
     * @param id l'ID della prenotazione da recuperare
     * @return l'oggetto Prenotazione corrispondente all'ID fornito, o null se non trovato
     */
    Prenotazione getPrenotazione(long id) throws AccessDeniedException;

    /**
     * Recupera tutte le prenotazioni.
     *
     * @return una lista di oggetti Prenotazione contenenti tutte le prenotazioni
     */
    List<PrenotazioneRequest> getAllPrenotazioni();

    /**
     * Recupera una lista di slot orari disponibili per una determinata data e durata.
     *
     * @param dataEOra la data e l'ora di inizio per verificare la disponibilità degli slot
     * @param durata   la durata di ciascuno slot in minuti
     * @return una lista di booleani che indicano la disponibilità degli slot orari
     */
    List<Boolean> getAvailableDates(String provincia, LocalDateTime dataEOra, int durata);

    /**
     * Aggiorna una prenotazione esistente.
     *
     * @param id                  l'ID della prenotazione da aggiornare
     * @param prenotazioneRequest l'oggetto contenente i nuovi dettagli della prenotazione
     */
    void updatePrenotazione(long id, PrenotazioneRequest prenotazioneRequest) throws AccessDeniedException;

    /**
     * Annulla una prenotazione esistente.
     *
     * @param id l'ID della prenotazione da annullare
     */
    void cancelPrenotazione(long id) throws AccessDeniedException, PaymentException;

    /**
     * Elimina una prenotazione specifica per ID.
     *
     * @param id l'ID della prenotazione da eliminare
     */
    void deletePrenotazione(long id) throws AccessDeniedException;
}