package br.com.dlp.financial_control_api.mapper;

import br.com.dlp.financial_control_api.dto.FinancialTransactionRequest;
import br.com.dlp.financial_control_api.dto.FinancialTransactionResponse;
import br.com.dlp.financial_control_api.entity.FinancialTransaction;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class FinancialTransactionMapper {
    private FinancialTransactionMapper() {
    }

    public static FinancialTransaction toEntity(FinancialTransactionRequest request) {
        if (request == null) { return null;}

        FinancialTransaction entity = new FinancialTransaction();
        entity.setType(request.getType());
        entity.setDescription(request.getDescription());
        entity.setGrossAmount(request.getGrossAmount());
        entity.setPaymentDate(request.getPaymentDate());
        entity.setPaymentType(request.getPaymentType());
        entity.setDiscounts(toDiscountEntityList(request.getDiscounts()));
        return entity;
    }

    public static FinancialTransactionResponse toResponse(FinancialTransaction entity) {
        if (entity == null) {return null;}

        FinancialTransactionResponse response = new FinancialTransactionResponse();
        response.setId(entity.getId());
        response.setType(entity.getType());
        response.setDescription(entity.getDescription());
        response.setStatus(entity.getStatus());
        response.setGrossAmount(entity.getGrossAmount());
        response.setPaymentDate(entity.getPaymentDate());
        response.setPaymentType(entity.getPaymentType());
        response.setCreationDate(entity.getCreationDate());
        response.setDiscounts(toDiscountResponseList(entity.getDiscounts()));
        return response;
    }

    private static List<FinancialTransaction.Discount>
    toDiscountEntityList(List<FinancialTransactionRequest.DiscountDTO> dtoList) {

        if (dtoList == null || dtoList.isEmpty()) {
            return Collections.emptyList();
        }
        return dtoList.stream()
                .map(dto -> new FinancialTransaction.Discount(
                        dto.getDescription(),
                        dto.getValue()))
                .collect(Collectors.toList());
    }

    private static List<FinancialTransactionResponse.DiscountDTO> toDiscountResponseList(
            List<FinancialTransaction.Discount> entityList) {
        if (entityList == null || entityList.isEmpty()) {
            return Collections.emptyList();
        }
        return entityList.stream()
                .map(discount -> new FinancialTransactionResponse.DiscountDTO(
                        discount.getDescription(),
                        discount.getValue()))
                .collect(Collectors.toList());
    }
}
