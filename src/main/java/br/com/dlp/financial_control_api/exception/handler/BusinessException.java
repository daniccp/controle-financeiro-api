package br.com.dlp.financial_control_api.exception.handler;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
