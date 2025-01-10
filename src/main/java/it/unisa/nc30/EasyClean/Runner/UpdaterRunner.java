package it.unisa.nc30.EasyClean.Runner;

import it.unisa.nc30.EasyClean.service.PrenotazioneServiceImpl;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class UpdaterRunner implements ApplicationRunner {

    private final PrenotazioneServiceImpl prenotazioneService;

    public UpdaterRunner(PrenotazioneServiceImpl prenotazioneService) {
        this.prenotazioneService = prenotazioneService;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            prenotazioneService.runnerStatusUpdater();
        } catch (Exception e) {
            // Log dell'errore
            System.err.println("Errore durante l'inizializzazione delle prenotazioni: " + e.getMessage());
        }
    }
}
