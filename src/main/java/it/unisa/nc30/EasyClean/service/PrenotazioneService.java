package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.PrenotazioneRequest;
import it.unisa.nc30.EasyClean.model.Prenotazione;
import jakarta.validation.constraints.NotNull;

import java.util.Collection;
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
    Prenotazione getPrenotazione(long id);

    /**
     * Aggiorna una prenotazione esistente.
     *
     * @param id                  l'ID della prenotazione da aggiornare
     * @param prenotazioneRequest l'oggetto contenente i nuovi dettagli della prenotazione
     */
    void updatePrenotazione(long id, PrenotazioneRequest prenotazioneRequest);

    /**
     * Elimina una prenotazione specifica per ID.
     *
     * @param id l'ID della prenotazione da eliminare
     */
    void deletePrenotazione(long id);

    /**
     * Recupera tutte le prenotazioni.
     *
     * @return una lista di oggetti Prenotazione contenenti tutte le prenotazioni
     */
    List<Prenotazione> getAllPrenotazioni();

    /**
     * Mappa una collezione di oggetti Prenotazione in una lista di oggetti PrenotazioneRequest.
     *
     * @param prenotazioni la collezione di oggetti Prenotazione da mappare
     * @return una lista di oggetti PrenotazioneRequest contenenti i dettagli delle prenotazioni
     */
    List<PrenotazioneRequest> mapToPrenotazioneRequest(@NotNull Collection<Prenotazione> prenotazioni);
}