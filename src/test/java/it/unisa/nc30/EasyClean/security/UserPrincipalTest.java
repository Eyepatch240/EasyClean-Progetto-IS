package it.unisa.nc30.EasyClean.security;

import it.unisa.nc30.EasyClean.StorageLogic.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserPrincipalTest {

    private Utente utente;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        utente = new Utente();
        utente.setId(7L);
        utente.setEmail("utente@example.com");
        utente.setPassword("encodedPassword");
        utente.setAdmin(false);
        principal = new UserPrincipal(utente);
    }

    @Test
    void getUtente() {
        assertSame(utente, principal.getUtente());
    }

    @Test
    void isAccountNonExpired() {
        assertTrue(principal.isAccountNonExpired());
    }

    @Test
    void isAccountNonLocked() {
        assertTrue(principal.isAccountNonLocked());
    }

    @Test
    void isCredentialsNonExpired() {
        assertTrue(principal.isCredentialsNonExpired());
    }

    @Test
    void isEnabled() {
        assertTrue(principal.isEnabled());
    }

    @Test
    void getAuthorities_ReturnsRoleUserForNormalUser() {
        Collection<? extends GrantedAuthority> authorities = principal.getAuthorities();

        assertEquals(1, authorities.size());
        assertEquals("ROLE_USER", authorities.iterator().next().getAuthority());
    }

    @Test
    void getAuthorities_ReturnsRoleAdminForAdminUser() {
        utente.setAdmin(true);

        Collection<? extends GrantedAuthority> authorities = principal.getAuthorities();

        assertEquals(List.of("ROLE_ADMIN"),
                authorities.stream().map(GrantedAuthority::getAuthority).toList());
    }

    @Test
    void hasRole() {
        assertTrue(principal.hasRole("ROLE_USER"));
        assertFalse(principal.hasRole("ROLE_ADMIN"));
    }

    @Test
    void getPassword() {
        assertEquals("encodedPassword", principal.getPassword());
    }

    @Test
    void getUsername() {
        assertEquals("utente@example.com", principal.getUsername());
    }

    @Test
    void getUserID() {
        assertEquals(7L, principal.getUserID());
    }
}
