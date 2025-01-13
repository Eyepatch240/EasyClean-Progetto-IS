package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import it.unisa.nc30.EasyClean.StorageLogic.model.Indirizzo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class UtenteProfileDTO {

    private boolean isAdmin;
    private String email;
    private String nome;
    private String cognome;
    private Indirizzo indirizzo;
    private String cellulare;

}
