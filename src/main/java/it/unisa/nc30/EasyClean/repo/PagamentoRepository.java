package it.unisa.nc30.EasyClean.repo;

import it.unisa.nc30.EasyClean.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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

    Pagamento findByPrenotazioneId(long id);
}