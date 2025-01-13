package it.unisa.nc30.EasyClean.security;

import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import it.unisa.nc30.EasyClean.StorageLogic.repo.UtenteRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Servizio per il caricamento dei dettagli dell'utente per l'autenticazione.
 * Implementa l'interfaccia UserDetailsService di Spring Security.
 */
@Service
public class InternalUserDetailService implements UserDetailsService {

    private final UtenteRepository repo;

    /**
     * Costruttore per dependency injection.
     *
     * @param repo la repository per l'accesso ai dati degli utenti.
     */
    public InternalUserDetailService(UtenteRepository repo) {
        this.repo = repo;
    }

    /**
     * Carica i dettagli dell'utente in base al nome utente (email).
     *
     * @param username L'email dell'utente da cercare.
     * @return Un oggetto UserDetails contenente i dettagli dell'utente.
     * @throws UsernameNotFoundException Se l'utente non viene trovato.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Utente utente = repo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));

        return new UserPrincipal(utente);
    }
}
