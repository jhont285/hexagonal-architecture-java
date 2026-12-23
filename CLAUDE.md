# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
./gradlew check                    # tests + Checkstyle, PMD, SpotBugs, JaCoCo 80% coverage gate
./gradlew test                     # tests only
./gradlew test --tests 'org.example.hexagonaltemplate.application.usecase.ProductServiceTest'
./gradlew test --tests '*ProductControllerTest.createProduct_ShouldReturnCreated'
./gradlew bootRun                  # http://localhost:8080, Swagger UI at /swagger-ui.html
./gradlew spotlessApply            # format (Palantir Java Format)
./gradlew test -PupdateOpenApi     # regenerate the committed OpenAPI contract
```

- Every `JavaCompile` task depends on `spotlessApply`, so compiling reformats source files in place. Expect formatting diffs after any build.
- ErrorProne + NullAway run at compile time. NullAway violations are **errors** in main code (JSpecify mode; the root package is `@NullMarked` via `package-info.java`) and are disabled for test compilation. Types are non-null by default; use `org.jspecify.annotations.Nullable` where null is allowed.
- `check` fails if instruction coverage (JaCoCo's default counter) drops below 80%.
- `config/git-hooks/pre-commit` runs `spotlessApply` on commit and re-stages the formatted files (enabled with `git config core.hooksPath config/git-hooks`). If a staged file also has unstaged changes, it only runs `spotlessCheck` and blocks the commit on violations.
- Reports: `build/reports/{jacoco/test/html,pmd,checkstyle,spotbugs}/`.
- Default Spring profile is `dev` (`application.yml`); `prod` profile exists as well.

## Architecture

Hexagonal (ports & adapters) under `org.example.hexagonaltemplate`, enforced by ArchUnit in `src/test/java/.../architecture/HexagonalArchitectureTest.java`, which runs as part of `test`. Rules to respect when adding code:

- `domain..` must not depend on `application..` or `infrastructure..` (or `jakarta.persistence`). `application..` must not depend on `infrastructure..`.
- Everything in `domain.ports..` must be an interface (`ports.in` = use cases, `ports.out` = repositories).
- Top-level non-interface, non-record classes in `infrastructure.adapters..` must end with `Adapter`, `Repository`, `Controller`, `MapperImpl`, `Handler`, or `ErrorCode`.

Request flow (Product is the reference feature to copy):

1. `ProductController` (web adapter) receives a `ProductRequest` DTO and maps it to a domain `CreateProductCommand` via `InfraProductMapper` (MapStruct, `componentModel = "spring"`).
2. The controller depends only on inbound port interfaces (`CreateProductUseCase`, `GetProductUseCase`).
3. `ProductService` in `application.usecase` implements those ports. It is a **plain class with no Spring annotations**. It is wired manually as a bean in `infrastructure/config/UseCasesConfig.java`, so new use-case services must be registered there.
4. Command → domain mapping happens in `domain/mapper/DomainProductMapper` (MapStruct with `Mappers.getMapper` / `INSTANCE`, not Spring-managed). It generates the `UUID` id.
5. The outbound port `ProductRepository` is implemented by `InMemoryProductRepository` (`@Component`, `ConcurrentHashMap`). There is no real database yet.

Domain types: models and commands are Java `record`s with Lombok `@Builder`. IDs are `UUID`. `domain/query/` is reserved for query objects.

### Error handling

- Domain errors: add a constant to `domain/exception/ErrorCode` (code `HEX-DOM-NNN` + `String.formatted` template) and throw via `ExceptionFactory` (`defer(...)` for `orElseThrow`, `throwEx`, `create`), which produces a `DomainException`.
- `infrastructure/adapters/in/web/error/GlobalExceptionHandler` converts these into RFC 7807 `ProblemDetail` responses with an `internal_code` property. Its `mapToHttpStatus` is an exhaustive `switch` over `ErrorCode`, so **every new `ErrorCode` needs a case there** or compilation fails.
- Bean-validation failures become `HEX-VAL-001` (`InfraErrorCode`) with a per-field `errors` array.

## Conventions

- `lombok.config` restricts Lombok to `@Getter`, `@Setter`, `@NoArgsConstructor`, `@RequiredArgsConstructor`, `@AllArgsConstructor`, `@Builder`, `@Slf4j`. Others (`@Data`, `@Value`, `@ToString`, `@EqualsAndHashCode`, `@SneakyThrows`, `@UtilityClass`, experimental, etc.) are compile errors. For utility classes, use `@NoArgsConstructor(access = AccessLevel.PRIVATE)` + `final`.
- Tests use the Object Mother pattern (`ProductMother`, `CreateProductCommandMother` in matching test packages) returning Lombok builders, e.g. `ProductMother.aDefaultProduct().build()`.
- Controller tests use `@WebMvcTest` + `@Import(InfraProductMapperImpl.class)` + `@MockitoBean` for the use-case ports. Fields injected by the framework carry `@SuppressWarnings("NullAway")`.
- MapStruct-generated `*MapperImpl` classes are excluded from SpotBugs and NullAway.
- OpenAPI contract: `src/test/resources/openapi/openapi.json` is the committed API contract. `OpenApiContractTest` fails if the SpringDoc-generated spec differs (reporting breaking changes via openapi-diff), and `ProductControllerTest` validates every interaction against it (openapi-request-validator, via `ContractValidators`; use `RESPONSE_CONTRACT` when a test sends an invalid request on purpose). After an intentional API change, run `./gradlew test -PupdateOpenApi` and commit the updated file. Error responses are reusable components registered in `web/error/ErrorResponsesOpenApiAdapter`; reference them with `@ApiResponse(responseCode = "404", ref = NOT_FOUND)` (add new ones there).
