package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.dto.AccessoRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class AutenticazioneServiceImpl implements AutenticazioneService {

    private final AuthenticationManager authManager;

    //private final JWTService jwtService;

    public AutenticazioneServiceImpl(AuthenticationManager authManager) {
        this.authManager = authManager;
    }

    public String verify(AccessoRequest request) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            return "Success";
        } catch (AuthenticationException e) {
            return "Failure";
        }
    }
}
