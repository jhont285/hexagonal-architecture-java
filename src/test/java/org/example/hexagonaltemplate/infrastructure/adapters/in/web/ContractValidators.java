package org.example.hexagonaltemplate.infrastructure.adapters.in.web;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.report.LevelResolver;
import com.atlassian.oai.validator.report.ValidationReport;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Validators that check HTTP interactions against the committed OpenAPI contract. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class ContractValidators {

    /** Checks both the request and the response. */
    static final OpenApiInteractionValidator CONTRACT = OpenApiInteractionValidator.createForSpecificationUrl(
                    OpenApiContractTest.CONTRACT_RESOURCE)
            .build();

    /** Checks only the response, for tests that send an invalid request on purpose. */
    static final OpenApiInteractionValidator RESPONSE_CONTRACT = OpenApiInteractionValidator.createForSpecificationUrl(
                    OpenApiContractTest.CONTRACT_RESOURCE)
            .withLevelResolver(LevelResolver.create()
                    .withLevel("validation.request", ValidationReport.Level.IGNORE)
                    .build())
            .build();
}
