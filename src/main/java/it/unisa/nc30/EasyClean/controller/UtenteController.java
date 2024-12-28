package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.service.UtenteService;
import it.unisa.nc30.EasyClean.service.UtenteServiceImpl;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/utente")
public class UtenteController {

    private final UtenteService service;

    public UtenteController(UtenteServiceImpl service) {
        this.service = service;
    }

    @PostMapping("/create")
    public void createUtente(@RequestBody Utente utente) {
        service.createUtente(utente);
    }

    @GetMapping("/get/{id}")
    public String getUtente(@PathVariable int id) {
        Utente utente = service.getUtenteById(id);
        return utente.getCognome();
    }

    @DeleteMapping("/delete/{id}")
    public void deleteUtente(@PathVariable int id) {
        service.deleteUtente(id);
    }

    @PutMapping("/update")
    public void updateUtente(@RequestBody Utente utente) {
        service.updateUtente(utente);
    }
}
