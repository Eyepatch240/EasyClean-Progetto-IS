package it.unisa.nc30.EasyClean.security;

import io.jsonwebtoken.JwtException;
import it.unisa.nc30.EasyClean.ApplicationLogic.service.JWTServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JWTFilterTest {

    @Mock
    private JWTServiceImpl jwtService;

    @Mock
    private ApplicationContext context;

    @Mock
    private InternalUserDetailService userDetailsService;

    @Mock
    private UserDetails userDetails;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JWTFilter jwtFilter;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/login", "/refresh-token", "/stripe/webhook", "/signup"})
    void doFilterInternal_SkipsAuthenticationForPublicEndpoints(String uri) throws Exception {
        when(request.getRequestURI()).thenReturn(uri);

        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, context);
    }

    @Test
    void doFilterInternal_ContinuesWithoutAuthenticationWhenCookiesAreMissing() throws Exception {
        when(request.getRequestURI()).thenReturn("/prenotazione");
        when(request.getCookies()).thenReturn(null);

        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, context);
    }

    @Test
    void doFilterInternal_ContinuesWithoutAuthenticationWhenAccessTokenCookieIsMissing() throws Exception {
        when(request.getRequestURI()).thenReturn("/prenotazione");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("refreshToken", "refresh")});

        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, context);
    }

    @Test
    void doFilterInternal_AuthenticatesUserWithValidToken() throws Exception {
        when(request.getRequestURI()).thenReturn("/prenotazione");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("accessToken", "valid-token")});
        when(jwtService.extractEmail("valid-token")).thenReturn("utente@example.com");
        when(context.getBean(InternalUserDetailService.class)).thenReturn(userDetailsService);
        when(userDetailsService.loadUserByUsername("utente@example.com")).thenReturn(userDetails);
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_USER"))).when(userDetails).getAuthorities();
        when(jwtService.validateToken("valid-token", userDetails)).thenReturn(true);

        jwtFilter.doFilterInternal(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        assertSame(userDetails, authentication.getPrincipal());
        assertEquals(List.of("ROLE_USER"),
                authentication.getAuthorities().stream().map(a -> a.getAuthority()).toList());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_DoesNotAuthenticateWhenTokenIsInvalid() throws Exception {
        when(request.getRequestURI()).thenReturn("/prenotazione");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("accessToken", "invalid-token")});
        when(jwtService.extractEmail("invalid-token")).thenReturn("utente@example.com");
        when(context.getBean(InternalUserDetailService.class)).thenReturn(userDetailsService);
        when(userDetailsService.loadUserByUsername("utente@example.com")).thenReturn(userDetails);
        when(jwtService.validateToken("invalid-token", userDetails)).thenReturn(false);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_DoesNotAuthenticateWhenEmailIsNull() throws Exception {
        when(request.getRequestURI()).thenReturn("/prenotazione");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("accessToken", "token")});
        when(jwtService.extractEmail("token")).thenReturn(null);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(context);
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_KeepsExistingAuthentication() throws Exception {
        Authentication existingAuthentication =
                new UsernamePasswordAuthenticationToken("utente@example.com", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(existingAuthentication);

        when(request.getRequestURI()).thenReturn("/prenotazione");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("accessToken", "token")});
        when(jwtService.extractEmail("token")).thenReturn("utente@example.com");

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertSame(existingAuthentication, SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(context);
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_IgnoresJwtExceptionAndContinuesFilterChain() throws Exception {
        when(request.getRequestURI()).thenReturn("/prenotazione");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("accessToken", "malformed")});
        when(jwtService.extractEmail("malformed")).thenThrow(new JwtException("Token non valido"));

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain, times(1)).doFilter(request, response);
    }
}
