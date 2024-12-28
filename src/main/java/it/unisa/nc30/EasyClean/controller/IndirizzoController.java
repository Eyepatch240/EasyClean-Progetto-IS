package it.unisa.nc30.EasyClean.controller;

import it.unisa.nc30.EasyClean.model.Indirizzo;
import it.unisa.nc30.EasyClean.model.Provincia;
import it.unisa.nc30.EasyClean.service.IndirizzoServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/indirizzo")
public class IndirizzoController {

    private final IndirizzoServiceImpl service;

    @PostMapping("/create")
    public void createUtente(@RequestBody Indirizzo indirizzo) {
        service.createIndirizzo(indirizzo);
    }

    @GetMapping("/get/{id}")
    public Provincia getIndirizzo(@PathVariable int id) {
        Indirizzo indirizzo = service.getIndirizzoById(id);
        return indirizzo.getProvincia();
    }

    @DeleteMapping("/delete/{id}")
    public void deleteUtente(@PathVariable int id) {
        service.deleteIndirizzo(id);
    }

    @PutMapping("/update")
    public void updateUtente(@RequestBody Indirizzo indirizzo) {
        service.updateIndirizzo(indirizzo);
    }
}
