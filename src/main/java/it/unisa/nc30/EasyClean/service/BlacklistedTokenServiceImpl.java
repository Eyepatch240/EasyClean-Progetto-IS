package it.unisa.nc30.EasyClean.service;

import it.unisa.nc30.EasyClean.repo.BlacklistedTokenRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class BlacklistedTokenServiceImpl {

    private final BlacklistedTokenRepository repo;

    public boolean isBlacklisted(String token) {
        return repo.existsById(token);
    }

}
