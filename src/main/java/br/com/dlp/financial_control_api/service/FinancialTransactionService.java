package br.com.dlp.financial_control_api.service;

import br.com.dlp.financial_control_api.dto.FinancialTransactionRequest;
import br.com.dlp.financial_control_api.dto.FinancialTransactionResponse;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.enums.TypeTransaction;

import java.time.LocalDateTime;
import java.util.List;


public interface FinancialTransactionService {

    FinancialTransactionResponse create(FinancialTransactionRequest dto);

    FinancialTransactionResponse findById(Long id);

    FinancialTransactionResponse update(Long id, FinancialTransactionRequest dto);

    List<FinancialTransactionResponse> findAll();

    List<FinancialTransactionResponse> findByStatus(StatusTransaction status);

    List<FinancialTransactionResponse> findByType(TypeTransaction type);

    List<FinancialTransactionResponse> getByPeriod(LocalDateTime start, LocalDateTime end);

    FinancialTransactionResponse markAsPaid(Long id);

    void delete(Long id);

}
