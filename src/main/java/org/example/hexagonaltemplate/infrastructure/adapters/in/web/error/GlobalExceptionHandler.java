package org.example.hexagonaltemplate.infrastructure.adapters.in.web.error;

import java.net.URI;
import java.util.List;
import java.util.Map;
import org.example.hexagonaltemplate.domain.exception.DomainException;
import org.example.hexagonaltemplate.domain.exception.ErrorCode;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, "Input validation failed");
        problemDetail.setTitle(InfraErrorCode.VALIDATION_FAILED.getMessage());
        problemDetail.setType(
                URI.create("https://api.example.com/errors/" + InfraErrorCode.VALIDATION_FAILED.getCode()));
        problemDetail.setProperty("internal_code", InfraErrorCode.VALIDATION_FAILED.getCode());

        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of(
                        "field",
                        f.getField(),
                        "message",
                        f.getDefaultMessage() != null ? f.getDefaultMessage() : "Invalid value"))
                .toList();
        problemDetail.setProperty("errors", errors);

        return handleExceptionInternal(ex, problemDetail, headers, status, request);
    }

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(DomainException ex) {
        HttpStatus status = mapToHttpStatus(ex.getErrorCode());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problemDetail.setTitle("Domain Rule Violation");
        problemDetail.setType(
                URI.create("https://api.example.com/errors/" + ex.getErrorCode().getCode()));
        problemDetail.setProperty("internal_code", ex.getErrorCode().getCode());
        return problemDetail;
    }

    private HttpStatus mapToHttpStatus(ErrorCode errorCode) {
        return switch (errorCode) {
            case PRODUCT_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID_PRODUCT_PRICE -> HttpStatus.BAD_REQUEST;
        };
    }
}
