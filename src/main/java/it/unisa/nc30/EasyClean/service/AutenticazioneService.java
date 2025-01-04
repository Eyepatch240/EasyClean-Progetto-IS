package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import it.unisa.nc30.EasyClean.dto.UtenteSummaryDTO;
import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.nio.file.AccessDeniedException;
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
    public boolean verify(AccessoRequest request);

    /**
     * Allega un token JWT come cookie alla risposta HTTP in caso di autenticazione riuscita.
     *
     * @param request  Oggetto {@link AccessoRequest} contenente l'email e la password dell'utente.
     * @param response Oggetto {@link HttpServletResponse} a cui allegare il token.
     */
    public void attachToken(AccessoRequest request, HttpServletResponse response);

    /**
     * Esegue il logout dell'utente, rimuovendo il token JWT dalla risposta HTTP.
     *
     * @param response Oggetto {@link HttpServletResponse} da cui rimuovere il token.
     */
    public void logout(HttpServletResponse response);

    /**
     * Recupera i dati di un utente specifico.
     *
     * @param id Identificativo univoco dell'utente.
     * @return Oggetto {@link Utente} contenente i dati dell'utente.
     * @throws EntityNotFoundException se nessun utente con l'id inserito è trovato.
     * @throws AccessDeniedException   Se l'accesso ai dati è negato.
     */
    public Utente getUserData(long id) throws EntityNotFoundException, AccessDeniedException;

    /**
     * Elimina i dati di un utente specifico.
     *
     * @param id Identificativo univoco dell'utente.
     * @throws EntityNotFoundException se nessun utente con l'id inserito è trovato.
     * @throws AccessDeniedException   Se l'accesso ai dati è negato.
     */
    public void deleteUserData(long id) throws EntityNotFoundException, AccessDeniedException;

    /**
     * Aggiorna i dati di un utente specifico.
     *
     * @param utente Oggetto {@link Utente} contenente i nuovi dati dell'utente.
     * @param id     Identificativo univoco dell'utente.
     * @throws EntityNotFoundException se nessun utente con l'id inserito è trovato.
     * @throws AccessDeniedException   Se l'accesso ai dati è negato.
     */
    public void updateUserData(Utente utente, long id) throws EntityNotFoundException, AccessDeniedException;

    /**
     * Recupera un elenco di tutti gli utenti registrati.
     *
     * @return Una lista di oggetti {@link UtenteSummaryDTO} contenenti i dati riassuntivi degli utenti.
     */
    public List<UtenteSummaryDTO> getAllUserSummaries();


    /**
     * Recupera  l'utente loggato.
     *
     * @return Utente loggato.
     * @throws org.springframework.security.access.AccessDeniedException Se l'utente non è autorizzato.
     */
    Utente getAuthorizedUser();

    /**
     * Recupera  ld dell'utente loggato.
     *
     * @return Utente loggato Id.
     * @throws org.springframework.security.access.AccessDeniedException Se l'utente non è autorizzato.
     */
    long getAuthorizedUserId();

    /**
     * Recupera Email dell'utente loggato.
     *
     * @return Utente loggato Email.
     * @throws org.springframework.security.access.AccessDeniedException Se l'utente non è autorizzato.
     */
    String getAuthorizedUserEmail();
}