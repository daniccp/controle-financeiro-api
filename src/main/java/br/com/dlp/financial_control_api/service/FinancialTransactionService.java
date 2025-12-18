package br.com.dlp.financial_control_api.service;

import br.com.dlp.financial_control_api.dto.FinancialTransactionRequest;
import br.com.dlp.financial_control_api.dto.FinancialTransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface FinancialTransactionService {

    FinancialTransactionResponse create(FinancialTransactionRequest dto);

    FinancialTransactionResponse findById(Long id);

    FinancialTransactionResponse update(Long id, FinancialTransactionRequest dto);

    Page<FinancialTransactionResponse> findAll(Pageable pageable);

    FinancialTransactionResponse markAsPaid(Long id);

    void delete(Long id);

}
