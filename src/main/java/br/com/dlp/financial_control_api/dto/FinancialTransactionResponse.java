package br.com.dlp.financial_control_api.dto;

import br.com.dlp.financial_control_api.enums.PaymentType;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.enums.TypeTransaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinancialTransactionResponse {
    private Long id;
    private TypeTransaction type;
    private String description;
    private StatusTransaction status;
    private BigDecimal grossAmount;
    private List<DiscountDTO> discounts;
    private BigDecimal netAmount;
    private LocalDateTime paymentDate;
    private String billingType;
    private PaymentType paymentType;
    private LocalDateTime creationDate;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DiscountDTO {
        private String description;
        private BigDecimal value;
    }
}



