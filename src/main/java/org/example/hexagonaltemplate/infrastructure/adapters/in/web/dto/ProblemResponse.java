package org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** OpenAPI schema of the RFC 7807 bodies built by {@code GlobalExceptionHandler}; documentation only. */
@Schema(name = "ProblemDetail", description = "RFC 7807 error response")
public record ProblemResponse(
        @Schema(format = "uri", example = "https://api.example.com/errors/HEX-DOM-001") String type,
        @Schema(example = "Domain Rule Violation") String title,
        @Schema(example = "404") int status,
        @Schema(example = "Product with ID 123e4567-e89b-12d3-a456-426614174000 not found.") String detail,
        @Schema(example = "/v1/api/products/123e4567-e89b-12d3-a456-426614174000") @Nullable String instance,
        @JsonProperty("internal_code") @Schema(example = "HEX-DOM-001") String internalCode,
        @Schema(description = "Present only for validation errors (HEX-VAL-001)") @Nullable
                List<FieldErrorResponse> errors) {

    @SuppressWarnings("PMD.UnusedAssignment") // false positive: reassigning a compact-constructor parameter
    public ProblemResponse {
        errors = errors == null ? null : List.copyOf(errors);
    }

    public record FieldErrorResponse(
            @Schema(example = "price") String field, @Schema(example = "Price must be positive") String message) {}
}
