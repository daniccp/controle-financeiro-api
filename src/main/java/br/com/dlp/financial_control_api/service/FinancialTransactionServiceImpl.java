package br.com.dlp.financial_control_api.service;

import br.com.dlp.financial_control_api.dto.FinancialTransactionRequest;
import br.com.dlp.financial_control_api.dto.FinancialTransactionResponse;
import br.com.dlp.financial_control_api.entity.FinancialTransaction;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.enums.TypeTransaction;
import br.com.dlp.financial_control_api.exception.handler.BusinessException;
import br.com.dlp.financial_control_api.exception.handler.ConflictException;
import br.com.dlp.financial_control_api.exception.handler.ResourceNotFoundException;
import br.com.dlp.financial_control_api.repository.FinancialTransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinancialTransactionServiceImpl implements FinancialTransactionService {

    private final FinancialTransactionRepository repository;

    @Override
    @Transactional
    public FinancialTransactionResponse create(FinancialTransactionRequest dto) {
        validateRequest(dto);

        if (dto.getPaymentDate() != null &&
                repository.existsByDescriptionAndPaymentDate(dto.getDescription(), dto.getPaymentDate())) {
            throw new ConflictException("Já existe uma transação com essa descrição e data de pagamento.");
        }

        FinancialTransaction entity = toEntity(dto);
        // Status será definido no @PrePersist da Entity
        // netAmount e creationDate também são calculados/definidos no @PrePersist

        FinancialTransaction saved = repository.save(entity);
        return toResponse(saved);
    }

    @Override
    public FinancialTransactionResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Override
    @Transactional
    public FinancialTransactionResponse update(Long id, FinancialTransactionRequest dto) {
        validateRequest(dto);

        FinancialTransaction entity = findEntityById(id);

        // Evitar duplicidade se paymentDate e description forem alterados
        if (dto.getPaymentDate() != null) {
            boolean isDifferentDescription = !Objects.equals(entity.getDescription(), dto.getDescription());
            boolean isDifferentPaymentDate = !Objects.equals(entity.getPaymentDate(), dto.getPaymentDate());

            if ((isDifferentDescription || isDifferentPaymentDate) &&
                    repository.existsByDescriptionAndPaymentDate(dto.getDescription(), dto.getPaymentDate())) {
                throw new ConflictException("Já existe uma transação com essa descrição e data de pagamento.");
            }
        }

        entity.setType(dto.getType());
        entity.setDescription(dto.getDescription());
        entity.setGrossAmount(dto.getGrossAmount());
        entity.setDiscounts(convertDtoToEntityDiscounts(dto.getDiscounts()));
        entity.setBillingType(dto.getBillingType());
        entity.setPaymentDate(dto.getPaymentDate());
        entity.setPaymentType(dto.getPaymentType());

        // netAmount será recalculado automaticamente pelo @PreUpdate da Entity

        FinancialTransaction saved = repository.save(entity);
        return toResponse(saved);
    }

    @Override
    public List<FinancialTransactionResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FinancialTransactionResponse> findByStatus(StatusTransaction status) {
        return repository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FinancialTransactionResponse> findByType(TypeTransaction type) {
        return repository.findByType(type)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FinancialTransactionResponse> getByPeriod(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new BusinessException("As duas datas (start e end) são obrigatórias.");
        }
        if (start.isAfter(end)) {
            throw new BusinessException("A data inicial não pode ser maior que a data final.");
        }

        return repository.findByCreationDateBetween(start, end)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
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
        // netAmount será recalculado automaticamente pelo @PreUpdate

        FinancialTransaction saved = repository.save(entity);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FinancialTransaction entity = findEntityById(id);
        repository.delete(entity);
    }

    // --------------------------
    // Métodos Auxiliares
    // --------------------------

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

        // Valida descontos (cada desconto >= 0) e soma dos descontos <= grossAmount
        List<FinancialTransactionRequest.DiscountDTO> dtoDiscounts = dto.getDiscounts();
        if (dtoDiscounts != null && !dtoDiscounts.isEmpty()) {
            BigDecimal totalDiscounts = dtoDiscounts.stream()
                    .filter(Objects::nonNull)
                    .map(d -> d.getValue() == null ? BigDecimal.ZERO : d.getValue())
                    .peek(v -> {
                        if (v.compareTo(BigDecimal.ZERO) < 0) {
                            throw new BusinessException("Desconto não pode ser negativo.");
                        }
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (dto.getGrossAmount() != null && totalDiscounts.compareTo(dto.getGrossAmount()) > 0) {
                throw new BusinessException("A soma dos descontos não pode ser maior que o valor bruto.");
            }
        }
    }

    private FinancialTransaction toEntity(FinancialTransactionRequest dto) {
        FinancialTransaction entity = new FinancialTransaction();
        entity.setType(dto.getType());
        entity.setDescription(dto.getDescription());
        entity.setGrossAmount(dto.getGrossAmount());
        entity.setDiscounts(convertDtoToEntityDiscounts(dto.getDiscounts()));
        entity.setBillingType(dto.getBillingType());
        entity.setPaymentDate(dto.getPaymentDate());
        entity.setPaymentType(dto.getPaymentType());
        // creationDate, status e netAmount serão definidos pelo @PrePersist
        return entity;
    }

    private List<FinancialTransaction.Discount> convertDtoToEntityDiscounts(
            List<FinancialTransactionRequest.DiscountDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return Collections.emptyList();
        }

        return dtoList.stream()
                .filter(Objects::nonNull)
                .map(d -> new FinancialTransaction.Discount(d.getDescription(), d.getValue()))
                .collect(Collectors.toList());
    }

    // ← MÉTODO CORRIGIDO: Agora retorna FinancialTransactionResponse.DiscountDTO
    private List<FinancialTransactionResponse.DiscountDTO> convertEntityToDtoDiscounts(
            List<FinancialTransaction.Discount> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }

        return list.stream()
                .map(d -> {
                    FinancialTransactionResponse.DiscountDTO dto =
                            new FinancialTransactionResponse.DiscountDTO();
                    dto.setDescription(d.getDescription());
                    dto.setValue(d.getValue());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private FinancialTransactionResponse toResponse(FinancialTransaction entity) {
        FinancialTransactionResponse resp = new FinancialTransactionResponse();
        resp.setId(entity.getId());
        resp.setType(entity.getType());
        resp.setDescription(entity.getDescription());
        resp.setStatus(entity.getStatus());
        resp.setGrossAmount(entity.getGrossAmount());
        resp.setDiscounts(convertEntityToDtoDiscounts(entity.getDiscounts()));
        resp.setNetAmount(entity.getNetAmount());
        resp.setPaymentDate(entity.getPaymentDate());
        resp.setBillingType(entity.getBillingType());
        resp.setPaymentType(entity.getPaymentType());
        resp.setCreationDate(entity.getCreationDate());
        return resp;
    }
}