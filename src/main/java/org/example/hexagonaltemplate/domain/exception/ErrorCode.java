package org.example.hexagonaltemplate.domain.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    PRODUCT_NOT_FOUND("HEX-DOM-001", "Product with ID %s not found."),
    INVALID_PRODUCT_PRICE("HEX-DOM-002", "Product price cannot be negative or zero.");

    private final String code;
    private final String messageTemplate;

    public String formatMessage(Object... args) {
        return messageTemplate.formatted(args);
    }
}
