package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;

/**
 * Interfaccia che definisce il servizio per la gestione dell'autenticazione degli utenti.
 * Questa interfaccia fornisce un metodo per verificare le credenziali di accesso e generare un token JWT.
 */
public interface AutenticazioneService {

    /**
     * Verifica le credenziali di accesso fornite dall'utente e genera un token JWT se l'autenticazione ha successo.
     *
     * @param request Oggetto {@link AccessoRequest} contenente l'email e la password dell'utente.
     * @return Una stringa rappresentante il token JWT generato in caso di autenticazione riuscita,
     *         oppure la stringa "failure" in caso di fallimento.
     */
    String verify(AccessoRequest request);
}