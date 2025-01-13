package it.unisa.nc30.EasyClean.StorageLogic.repo;

import it.unisa.nc30.EasyClean.StorageLogic.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository per la gestione dei token di refresh.
 * Estende {@link JpaRepository} per operazioni CRUD su entità {@link RefreshToken}.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Integer> {

    /**
     * Trova un token di refresh in base al valore del token.
     *
     * @param token Il valore del token da cercare.
     * @return Un {@link Optional} contenente il token di refresh trovato, se presente.
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Elimina tutti i token di refresh scaduti.
     *
     * @param now La data e ora corrente per determinare quali token sono scaduti.
     */
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiresAt < :now")
    void deleteExpiredTokens(@Param("now") LocalDateTime now);

    void deleteAllByUtente_Id(long id);

}
