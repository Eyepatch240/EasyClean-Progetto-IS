package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.ApplicationLogic.dto.UtenteFormRequest;
import org.springframework.transaction.annotation.Transactional;

public interface RegistrazioneService {

    /**
     * Esegue la registrazione di un nuovo utente nel sistema.
     * Questo metodo è transazionale, il che significa che tutte le operazioni di database
     * eseguite all'interno di questo metodo verranno gestite come una singola transazione.
     * Se si verifica un'eccezione durante l'esecuzione, la transazione verrà annullata (rollback).
     *
     * @param request Oggetto {@link UtenteFormRequest} contenente i dati necessari per la registrazione dell'utente.
     */
    @Transactional
    void registrazioneUtente(UtenteFormRequest request);

}
