package it.unisa.nc30.EasyClean.model;

// TODO: 11/01/2025  rinnovare e sistemare la gestione degli stati in prenotazione
public enum Stato {
    DA_PAGARE,
    IN_ATTESA,// Prenotazione non ancora svolta
    IN_CORSO,
    CONCLUSA,
    ANNULLATA
}