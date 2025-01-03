package it.unisa.nc30.EasyClean.repo;

import it.unisa.nc30.EasyClean.model.BlacklistedToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, String> {
}
