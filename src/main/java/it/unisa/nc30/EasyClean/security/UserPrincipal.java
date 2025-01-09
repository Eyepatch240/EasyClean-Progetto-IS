package it.unisa.nc30.EasyClean.security;

import it.unisa.nc30.EasyClean.model.Utente;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Classe che rappresenta i dettagli dell'utente per l'autenticazione Spring Security.
 * Implementa l'interfaccia UserDetails per fornire le informazioni necessarie.
 */
public class UserPrincipal implements UserDetails {

    private final Utente utente;

    /**
     * Costruttore che inizializza l'oggetto UserPrincipal con un'istanza di Utente.
     *
     * @param utente L'oggetto Utente contenente i dettagli dell'utente.
     */
    public UserPrincipal(Utente utente) {
        this.utente = utente;
    }

    /**
     * Restituisce le autorizzazioni (ruoli) dell'utente.
     *
     * @return Una collezione di GrantedAuthority rappresentanti i ruoli dell'utente.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = utente.isAdmin() ? "ROLE_ADMIN" : "ROLE_USER";
        return List.of(new SimpleGrantedAuthority(role));
    }

    /**
     * Restituisce la password dell'utente.
     *
     * @return La password dell'utente.
     */
    @Override
    public String getPassword() {
        return utente.getPassword();
    }

    /**
     * Restituisce l'username dell'utente, che in questo caso è l'email.
     *
     * @return L'email dell'utente.
     */
    @Override
    public String getUsername() {
        return utente.getEmail();
    }

    public long getUserID() {
        return utente.getId();
    }

    public boolean hasRole(String role) {
        return this.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(role));
    }

    public Utente getUtente() {return utente;}

    /**
     * Indica se l'account dell'utente è scaduto.
     *
     * @return true se l'account non è scaduto, false altrimenti.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indica se l'account dell'utente è bloccato.
     *
     * @return true se l'account non è bloccato, false altrimenti.
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Indica se le credenziali dell'utente sono scadute.
     *
     * @return true se le credenziali non sono scadute, false altrimenti.
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indica se l'account dell'utente è abilitato.
     *
     * @return true se l'account è abilitato, false altrimenti.
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
