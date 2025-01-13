package it.unisa.nc30.EasyClean.ApplicationLogic.service;

import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import org.springframework.transaction.annotation.Transactional;

public interface IndirizzoService {

    void createIndirizzo(Indirizzo indirizzo);

    Indirizzo getIndirizzoById(long id);

    @Transactional
    void updateIndirizzo(Indirizzo indirizzo);

    void deleteIndirizzo(long id);
}
