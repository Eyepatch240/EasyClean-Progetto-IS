package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.model.Prenotazione;

import java.nio.file.AccessDeniedException;
import java.util.List;

public interface PrenotazioneService {

    /**
     * Crea una nuova prenotazione.
     *
     * @param prenotazioneRequest l'oggetto contenente i dettagli della prenotazione da creare
     */
    void creazionePrenotazione(PrenotazioneRequest prenotazioneRequest);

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
     * Aggiorna una prenotazione esistente.
     *
     * @param id                  l'ID della prenotazione da aggiornare
     * @param prenotazioneRequest l'oggetto contenente i nuovi dettagli della prenotazione
     */
    void updatePrenotazione(long id, PrenotazioneRequest prenotazioneRequest) throws AccessDeniedException;

    /** Annulla una prenotazione esistente.
     * @param id l'ID della prenotazione da annullare
     */
    void cancelPrenotazione(long id) throws AccessDeniedException;

    /**
     * Elimina una prenotazione specifica per ID.
     *
     * @param id l'ID della prenotazione da eliminare
     */
    void deletePrenotazione(long id) throws AccessDeniedException;

    /**
     * Recupera tutte le prenotazioni.
     *
     * @return una lista di oggetti Prenotazione contenenti tutte le prenotazioni
     */
    List<PrenotazioneRequest> getAllPrenotazioni();
}