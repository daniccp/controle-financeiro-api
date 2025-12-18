package br.com.dlp.financial_control_api.mapper;


import br.com.dlp.financial_control_api.dto.FinancialTransactionRequest;
import br.com.dlp.financial_control_api.dto.FinancialTransactionResponse;
import br.com.dlp.financial_control_api.entity.FinancialTransaction;
import br.com.dlp.financial_control_api.enums.PaymentType;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.enums.TypeTransaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FinancialTransactionMapperTest {
    @Test
    @DisplayName("Deve converter FinancialTransactionRequest em Entity corretamente")
    void shouldMapRequestToEntity() {
        // Arrange
        FinancialTransactionRequest.DiscountDTO discount =
                new FinancialTransactionRequest.DiscountDTO(
                        "Desconto teste", BigDecimal.valueOf(10)
                );

        FinancialTransactionRequest request = new FinancialTransactionRequest(
                TypeTransaction.DEBIT,
                "Compra no mercado",
                BigDecimal.valueOf(100),
                List.of(discount),
                LocalDateTime.now(),
                PaymentType.DEBIT_CARD
        );

               FinancialTransaction entity =
                FinancialTransactionMapper.toEntity(request);

        assertNotNull(entity);
        assertEquals(TypeTransaction.DEBIT, entity.getType());
        assertEquals("Compra no mercado", entity.getDescription());
        assertEquals(BigDecimal.valueOf(100), entity.getGrossAmount());
        assertEquals(PaymentType.DEBIT_CARD, entity.getPaymentType());

        assertNotNull(entity.getDiscounts());
        assertEquals(1, entity.getDiscounts().size());
        assertEquals("Desconto teste", entity.getDiscounts().get(0).getDescription());
        assertEquals(BigDecimal.valueOf(10), entity.getDiscounts().get(0).getValue());
    }

    @Test
    @DisplayName("Deve retornar null ao converter Request nulo")
    void shouldReturnNullWhenRequestIsNull() {
        FinancialTransaction entity =
                FinancialTransactionMapper.toEntity(null);

        assertNull(entity);
    }

    @Test
    @DisplayName("Deve converter Entity em Response corretamente")
    void shouldMapEntityToResponse() {
        // Arrange
        FinancialTransaction.Discount discount =
                new FinancialTransaction.Discount(
                        "Desconto taxa", BigDecimal.valueOf(5)
                );

        FinancialTransaction entity = new FinancialTransaction();
        entity.setId(1L);
        entity.setType(TypeTransaction.CREDIT);
        entity.setDescription("Salário");
        entity.setStatus(StatusTransaction.PAID);
        entity.setGrossAmount(BigDecimal.valueOf(2000));
        entity.setPaymentDate(LocalDateTime.now());
        entity.setPaymentType(PaymentType.INSTANT_PAYMENT);
        entity.setCreationDate(LocalDateTime.now());
        entity.setDiscounts(List.of(discount));


        FinancialTransactionResponse response =
                FinancialTransactionMapper.toResponse(entity);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(TypeTransaction.CREDIT, response.getType());
        assertEquals("Salário", response.getDescription());
        assertEquals(StatusTransaction.PAID, response.getStatus());
        assertEquals(BigDecimal.valueOf(2000), response.getGrossAmount());
        assertEquals(PaymentType.INSTANT_PAYMENT, response.getPaymentType());

        assertNotNull(response.getDiscounts());
        assertEquals(1, response.getDiscounts().size());
        assertEquals("Desconto taxa", response.getDiscounts().get(0).getDescription());
        assertEquals(BigDecimal.valueOf(5), response.getDiscounts().get(0).getValue());
    }

    @Test
    @DisplayName("Deve retornar null ao converter Entity nula")
    void shouldReturnNullWhenEntityIsNull() {
        FinancialTransactionResponse response =
                FinancialTransactionMapper.toResponse(null);
        assertNull(response);
    }
}

