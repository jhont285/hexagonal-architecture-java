package org.example.hexagonaltemplate.infrastructure.adapters.in.web.error;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.io.UncheckedIOException;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProblemResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;

/**
 * Registers the error responses produced by {@link GlobalExceptionHandler} as reusable OpenAPI components, so
 * controllers can reference them with {@code @ApiResponse(responseCode = "404", ref = NOT_FOUND)}.
 */
@Component
@SuppressWarnings("PMD.LawOfDemeter") // swagger-models is a fluent, mutable builder API
public class ErrorResponsesOpenApiAdapter implements OpenApiCustomizer {

    public static final String NOT_FOUND = "NotFound";
    public static final String BAD_REQUEST = "BadRequest";

    private static final String PROBLEM_JSON = "application/problem+json";

    @Override
    public void customise(OpenAPI openApi) {
        Components components = openApi.getComponents();
        if (components == null) {
            components = new Components();
            openApi.setComponents(components);
        }
        ModelConverters.getInstance(true).readAll(ProblemResponse.class).forEach(components::addSchemas);

        components.addResponses(
                NOT_FOUND,
                problemResponse(
                        "Resource not found",
                        "HEX-DOM-001",
                        "Product not found error",
                        """
                        {
                          "type": "https://api.example.com/errors/HEX-DOM-001",
                          "title": "Domain Rule Violation",
                          "status": 404,
                          "detail": "Product with ID 123e4567-e89b-12d3-a456-426614174000 not found.",
                          "instance": "/v1/api/products/123e4567-e89b-12d3-a456-426614174000",
                          "internal_code": "HEX-DOM-001"
                        }
                        """));
        components.addResponses(
                BAD_REQUEST,
                problemResponse(
                        "Invalid input",
                        "HEX-VAL-001",
                        "Validation error",
                        """
                        {
                          "type": "https://api.example.com/errors/HEX-VAL-001",
                          "title": "Constraint Violation",
                          "status": 400,
                          "detail": "Input validation failed",
                          "instance": "/v1/api/products",
                          "internal_code": "HEX-VAL-001",
                          "errors": [{ "field": "price", "message": "Price must be positive" }]
                        }
                        """));
    }

    private static ApiResponse problemResponse(
            String description, String exampleName, String exampleSummary, String exampleJson) {
        Example example = new Example().summary(exampleSummary).value(parse(exampleJson));
        MediaType mediaType =
                new MediaType().schema(new Schema<>().$ref("ProblemDetail")).addExamples(exampleName, example);
        return new ApiResponse().description(description).content(new Content().addMediaType(PROBLEM_JSON, mediaType));
    }

    private static Object parse(String json) {
        try {
            return Json.mapper().readTree(json);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }
}
