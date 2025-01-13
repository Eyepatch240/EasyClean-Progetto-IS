package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteProfileDTO;
import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteSummaryDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * Interfaccia che definisce i servizi per la gestione dell'autenticazione e degli utenti.
 */
public interface AutenticazioneService {

    /**
     * Esegue il login dell'utente, generando e aggiungendo un token JWT alla risposta HTTP.
     *
     * @param request Oggetto {@link AccessoRequest} contenente le credenziali dell'utente.
     * @param response Oggetto {@link HttpServletResponse} a cui aggiungere il token JWT.
     */
    void login(AccessoRequest request, HttpServletResponse response);

    /**
     * Esegue il logout dell'utente, rimuovendo il token JWT dalla risposta HTTP.
     *
     * @param request Oggetto {@link HttpServletRequest} da cui ottenere il token JWT.
     * @param response Oggetto {@link HttpServletResponse} da cui rimuovere il token JWT.
     */
    void logout(HttpServletRequest request, HttpServletResponse response);
    /**
     * Aggiorna il token di accesso dell'utente, generando un nuovo token JWT e aggiungendolo alla risposta HTTP.
     *
     * @param request Oggetto {@link HttpServletRequest} da cui ottenere il token JWT attuale.
     * @param response Oggetto {@link HttpServletResponse} a cui aggiungere il nuovo token JWT.
     */
    void refreshAccessToken(HttpServletRequest request, HttpServletResponse response);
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