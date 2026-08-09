package org.example.hexagonaltemplate.infrastructure.adapters.in.web.error;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum InfraErrorCode {
    VALIDATION_FAILED("HEX-VAL-001", "Constraint Violation", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
