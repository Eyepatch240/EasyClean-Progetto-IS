package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import org.springframework.transaction.annotation.Transactional;

/**
 * Interfaccia che definisce i servizi relativi alla gestione degli indirizzi.
 * Fornisce metodi per la creazione, lettura, aggiornamento e cancellazione di un indirizzo.
 */
public interface IndirizzoService {

    /**
     * Crea un nuovo indirizzo nel sistema.
     *
     * @param indirizzo l'oggetto {@link Indirizzo} da creare.
     */
    void createIndirizzo(Indirizzo indirizzo);

    /**
     * Recupera un indirizzo dal sistema in base al suo ID.
     *
     * @param id l'identificativo univoco dell'indirizzo da recuperare.
     * @return l'oggetto {@link Indirizzo} corrispondente all'ID specificato.
     */
    Indirizzo getIndirizzoById(long id);

    /**
     * Aggiorna un indirizzo esistente nel sistema.
     * L'operazione è transazionale, garantendo la consistenza dei dati.
     *
     * @param indirizzo l'oggetto {@link Indirizzo} con i dati aggiornati.
     */
    @Transactional
    void updateIndirizzo(Indirizzo indirizzo);

    /**
     * Elimina un indirizzo dal sistema in base al suo ID.
     *
     * @param id l'identificativo univoco dell'indirizzo da eliminare.
     */
    void deleteIndirizzo(long id);
}
