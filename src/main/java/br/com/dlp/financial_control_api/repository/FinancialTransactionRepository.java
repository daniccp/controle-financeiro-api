package br.com.dlp.financial_control_api.repository;

import br.com.dlp.financial_control_api.entity.FinancialTransaction;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.enums.TypeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {

    List<FinancialTransaction> findByPaymentDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    boolean existsByDescriptionAndPaymentDate(String description, LocalDateTime paymentDate);

    List<FinancialTransaction> findByStatus(StatusTransaction status);

    List<FinancialTransaction> findByType(TypeTransaction type);

    List<FinancialTransaction> findByCreationDateBetween(LocalDateTime start, LocalDateTime end);

}
