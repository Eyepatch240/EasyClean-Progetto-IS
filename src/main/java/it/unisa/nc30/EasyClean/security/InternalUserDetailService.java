package it.unisa.nc30.EasyClean.security;

import it.unisa.nc30.EasyClean.model.Utente;
import it.unisa.nc30.EasyClean.repo.UtenteRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class InternalUserDetailService implements UserDetailsService {

    private final UtenteRepository repo;

    public InternalUserDetailService(UtenteRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Utente utente = repo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));

        return new UserPrincipal(utente);
    }
}
