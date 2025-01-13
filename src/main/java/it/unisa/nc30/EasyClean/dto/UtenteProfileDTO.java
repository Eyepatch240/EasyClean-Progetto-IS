package it.unisa.nc30.EasyClean.dto;

import it.unisa.nc30.EasyClean.model.Indirizzo;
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
