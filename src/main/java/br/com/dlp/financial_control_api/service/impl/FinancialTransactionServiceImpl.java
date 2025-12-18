package br.com.dlp.financial_control_api.service.impl;

import br.com.dlp.financial_control_api.dto.FinancialTransactionRequest;
import br.com.dlp.financial_control_api.dto.FinancialTransactionResponse;
import br.com.dlp.financial_control_api.entity.FinancialTransaction;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.exception.handler.BusinessException;
import br.com.dlp.financial_control_api.exception.handler.ConflictException;
import br.com.dlp.financial_control_api.exception.handler.ResourceNotFoundException;
import br.com.dlp.financial_control_api.mapper.FinancialTransactionMapper;
import br.com.dlp.financial_control_api.repository.FinancialTransactionRepository;
import br.com.dlp.financial_control_api.service.FinancialTransactionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class FinancialTransactionServiceImpl implements FinancialTransactionService {

    private final FinancialTransactionRepository repository;

    @Override
    public FinancialTransactionResponse create(FinancialTransactionRequest dto) {
        validateRequest(dto);

        if (dto.getPaymentDate() != null &&
                repository.existsByDescriptionAndPaymentDate(dto.getDescription(), dto.getPaymentDate())) {
            throw new ConflictException("Já existe uma transação com essa descrição e data de pagamento.");
        }

        FinancialTransaction entity = FinancialTransactionMapper.toEntity(dto);
        FinancialTransaction saved = repository.save(entity);
        return FinancialTransactionMapper.toResponse(saved);
    }

    @Override
    public FinancialTransactionResponse findById(Long id) {
        return FinancialTransactionMapper.toResponse(findEntityById(id));
    }

    @Override
    @Transactional
    public FinancialTransactionResponse update(Long id, FinancialTransactionRequest dto) {
        validateRequest(dto);
        FinancialTransaction entity = findEntityById(id);

        if (dto.getPaymentDate() != null) {
            boolean changedDescription = !Objects.equals(entity.getDescription(), dto.getDescription());
            boolean changedPaymentDate = !Objects.equals(entity.getPaymentDate(), dto.getPaymentDate());

            if ((changedDescription || changedPaymentDate) &&
                    repository.existsByDescriptionAndPaymentDate(dto.getDescription(), dto.getPaymentDate())) {
                throw new ConflictException("Já existe uma transação com essa descrição e data de pagamento.");
            }
        }
        entity.setType(dto.getType());
        entity.setDescription(dto.getDescription());
        entity.setGrossAmount(dto.getGrossAmount());
        entity.setPaymentDate(dto.getPaymentDate());
        entity.setPaymentType(dto.getPaymentType());
        entity.setDiscounts(
                FinancialTransactionMapper.toEntity(dto).getDiscounts());
        return FinancialTransactionMapper.toResponse(repository.save(entity));
    }

    @Override
    public Page<FinancialTransactionResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(FinancialTransactionMapper::toResponse);
    }

    @Override
    @Transactional
    public FinancialTransactionResponse markAsPaid(Long id) {
        FinancialTransaction entity = findEntityById(id);

        if (entity.getStatus() == StatusTransaction.PAID) {
            throw new ConflictException("A transação já está paga.");
        }
        entity.setStatus(StatusTransaction.PAID);
        entity.setPaymentDate(LocalDateTime.now());
        return FinancialTransactionMapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        repository.delete(findEntityById(id));
    }

    private FinancialTransaction findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada."));
    }

    private void validateRequest(FinancialTransactionRequest dto) {
        if (dto == null) {
            throw new BusinessException("Request inválido.");
        }
        if (dto.getType() == null) {
            throw new BusinessException("Tipo da transação é obrigatório.");
        }
        if (dto.getDescription() == null || dto.getDescription().isBlank()) {
            throw new BusinessException("Descrição é obrigatória.");
        }
        if (dto.getGrossAmount() == null || dto.getGrossAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Valor bruto deve ser maior ou igual a zero.");
        }
    }
}
