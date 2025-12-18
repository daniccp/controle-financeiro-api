package br.com.dlp.financial_control_api.repository;

import br.com.dlp.financial_control_api.entity.FinancialTransaction;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.enums.TypeTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {

    boolean existsByDescriptionAndPaymentDate(String description, LocalDateTime paymentDate);

    List<FinancialTransaction> findByStatus(StatusTransaction status);

    Page<FinancialTransaction> findByStatus(StatusTransaction status, Pageable pageable);

    List<FinancialTransaction> findByType(TypeTransaction type);

    Page<FinancialTransaction> findByType(TypeTransaction type, Pageable pageable);

    Optional<FinancialTransaction>
    findByDescriptionAndPaymentDate(String description, LocalDateTime paymentDate);

}
