package it.unisa.nc30.EasyClean.StorageLogic.repo;

import it.unisa.nc30.EasyClean.StorageLogic.model.Pagamento;
import it.unisa.nc30.EasyClean.StorageLogic.model.Prenotazione;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository per la gestione delle operazioni CRUD sul modello Pagamento.
 */
@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    /**
     * Trova un pagamento in base all'ID della sessione.
     *
     * @param sessionId l'ID della sessione
     * @return un Optional contenente il pagamento se trovato, altrimenti un Optional vuoto
     */
    Optional<Pagamento> findByPaymentId(String sessionId);

    @Query("SELECT prenotazione FROM Pagamento p JOIN p.prenotazioni prenotazione WHERE p.id = :pagamentoId ORDER BY prenotazione.dataEOra DESC")
    List<Prenotazione> findPrenotazioniByPagamentoId(@Param("pagamentoId") Long pagamentoId);

    @Query("SELECT p FROM Pagamento p JOIN p.prenotazioni prenotazione WHERE prenotazione.id = :prenotazioneId")
    Optional<Pagamento> findByPrenotazioneId(@Param("prenotazioneId") Long prenotazioneId);
}