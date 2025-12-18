package br.com.dlp.financial_control_api.entity;

import br.com.dlp.financial_control_api.enums.PaymentType;
import br.com.dlp.financial_control_api.enums.StatusTransaction;
import br.com.dlp.financial_control_api.enums.TypeTransaction;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "transacao_financeira")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinancialTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_transacao", nullable = false, length = 20)
    private TypeTransaction type;

    @Column(name = "descricao", nullable = false, length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTransaction status;

    @Column(name = "valor_bruto", nullable = false, precision = 15, scale = 2)
    private BigDecimal grossAmount;

    @Type(JsonType.class)
    @Column(name = "descontos", columnDefinition = "json")
    private List<Discount> discounts;

    @Column(name = "valor_liquido", nullable = false, precision = 15, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "data_pagamento")
    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cobranca", length = 50)
    private PaymentType paymentType;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime creationDate;

    @PrePersist
    protected void onCreate() {
        this.creationDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = StatusTransaction.PENDING;
        }
        calculateNetAmount();
    }

    @PreUpdate
    protected void onUpdate() {

        calculateNetAmount();
        if (this.status == StatusTransaction.PAID && this.paymentDate == null) {
            this.paymentDate = LocalDateTime.now();
        }
    }

    private void calculateNetAmount() {
        if (grossAmount == null) {
            netAmount = BigDecimal.ZERO;
            return;
        }
        BigDecimal totalDiscounts = (discounts == null)
                ? BigDecimal.ZERO
                : discounts.stream()
                .map(d -> d.getValue() == null ? BigDecimal.ZERO : d.getValue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        netAmount = grossAmount.subtract(totalDiscounts);

        if (netAmount.compareTo(BigDecimal.ZERO) < 0) {
            netAmount = BigDecimal.ZERO;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Discount {
        private String description;
        private BigDecimal value;
    }
}

