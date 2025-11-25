package br.com.dlp.financial_control_api.dto;

import br.com.dlp.financial_control_api.enums.PaymentType;
import br.com.dlp.financial_control_api.enums.TypeTransaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinancialTransactionRequest {

    @NotNull(message = "O tipo da transação é obrigatório.")
    private TypeTransaction type;

    @NotBlank(message = "A descrição é obrigatória.")
    private String description;

    @NotNull(message = "O valor bruto é obrigatório.")
    @PositiveOrZero(message = "O valor bruto não pode ser negativo.")
    private BigDecimal grossAmount;

    private List<DiscountDTO> discounts;

    private LocalDateTime paymentDate;

    private String billingType;

    private PaymentType paymentType;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DiscountDTO {

        @NotBlank(message = "A descrição do desconto é obrigatória.")
        private String description;

        @PositiveOrZero(message = "O valor do desconto não pode ser negativo.")
        private BigDecimal value;

    }
}

