package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.model.Indirizzo;
import org.springframework.transaction.annotation.Transactional;

public interface IndirizzoService {

    void createIndirizzo(Indirizzo indirizzo);

    Indirizzo getIndirizzoById(int id);

    @Transactional
    void updateIndirizzo(Indirizzo indirizzo);


    void deleteIndirizzo(int id);
}

