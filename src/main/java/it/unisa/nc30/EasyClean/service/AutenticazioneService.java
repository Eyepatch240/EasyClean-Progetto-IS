package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * Interfaccia che definisce i servizi per la gestione dell'autenticazione e degli utenti.
 */
public interface AutenticazioneService {

    /**
     * Verifica le credenziali di accesso fornite dall'utente.
     *
     * @param request Oggetto {@link AccessoRequest} contenente l'email e la password dell'utente.
     * @return {@code true} se le credenziali sono valide, {@code false} altrimenti.
     */
    boolean verify(AccessoRequest request);

    /**
     * Allega un token JWT come cookie alla risposta HTTP in caso di autenticazione riuscita.
     *
     * @param request Oggetto {@link AccessoRequest} contenente l'email e la password dell'utente.
     * @param response Oggetto {@link HttpServletResponse} a cui allegare il token.
     */
    void attachToken(AccessoRequest request, HttpServletResponse response);

    /**
     * Esegue il logout dell'utente, rimuovendo il token JWT dalla risposta HTTP.
     *
     * @param response Oggetto {@link HttpServletResponse} da cui rimuovere il token.
     */
    void logout(HttpServletResponse response);

    /**
     * Recupera il profilo dell'utente attualmente autenticato.
     *
     * @return Un oggetto {@link UtenteProfileDTO} contenente i dettagli del profilo dell'utente.
     */
    UtenteProfileDTO getUser();

    /**
     * Recupera il profilo di un utente specifico tramite il suo ID.
     *
     * @param id L'ID dell'utente di cui si desidera ottenere il profilo.
     * @return Un oggetto {@link UtenteProfileDTO} contenente i dettagli del profilo dell'utente.
     */
    UtenteProfileDTO getUser(long id);

    /**
     * Aggiorna i dati dell'utente attualmente autenticato.
     *
     * @param request Oggetto {@link UtenteFormRequest} contenente i nuovi dati dell'utente.
     */
    void updateUser(UtenteFormRequest request);

    /**
     * Aggiorna i dati di un utente specifico tramite il suo ID.
     *
     * @param request Oggetto {@link UtenteFormRequest} contenente i nuovi dati dell'utente.
     * @param id L'ID dell'utente da aggiornare.
     */
    void updateUser(UtenteFormRequest request, long id);

    /**
     * Elimina l'utente attualmente autenticato.
     */
    void deleteUser();

    /**
     * Elimina un utente specifico tramite il suo ID.
     *
     * @param id L'ID dell'utente da eliminare.
     */
    void deleteUser(long id);

    /**
     * Recupera un elenco di tutti gli utenti registrati.
     *
     * @return Una lista di oggetti {@link UtenteSummaryDTO} contenenti i dati riassuntivi degli utenti.
     */
    List<UtenteSummaryDTO> getAllUserSummaries();

}