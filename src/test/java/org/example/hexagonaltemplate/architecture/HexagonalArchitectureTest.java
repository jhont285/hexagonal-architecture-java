package org.example.hexagonaltemplate.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
        packages = "org.example.hexagonaltemplate",
        importOptions = com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests.class)
public class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domain_should_not_depend_on_infrastructure = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule domain_should_not_depend_on_application = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..application..");

    @ArchTest
    static final ArchRule application_should_not_depend_on_infrastructure = noClasses()
            .that()
            .resideInAPackage("..application..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule ports_should_be_interfaces =
            classes().that().resideInAPackage("..domain.ports..").should().beInterfaces();

    @ArchTest
    static final ArchRule adapters_should_have_proper_suffix = classes()
            .that()
            .resideInAPackage("..infrastructure.adapters..")
            .and()
            .areNotInterfaces()
            .and()
            .areNotRecords()
            .and()
            .areTopLevelClasses()
            .should()
            .haveSimpleNameEndingWith("Adapter")
            .orShould()
            .haveSimpleNameEndingWith("Repository")
            .orShould()
            .haveSimpleNameEndingWith("Controller")
            .orShould()
            .haveSimpleNameEndingWith("MapperImpl")
            .orShould()
            .haveSimpleNameEndingWith("Handler")
            .orShould()
            .haveSimpleNameEndingWith("ErrorCode");

    @ArchTest
    static final ArchRule domain_should_not_use_jakarta_persistence = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("jakarta.persistence..");

    @ArchTest
    static final ArchRule hexagonal_architecture_is_respected =
            com.tngtech.archunit.library.Architectures.onionArchitecture()
                    .withOptionalLayers(true)
                    .domainModels("org.example.hexagonaltemplate.domain.model..")
                    .domainServices(
                            "org.example.hexagonaltemplate.domain.service..",
                            "org.example.hexagonaltemplate.domain.command..",
                            "org.example.hexagonaltemplate.domain.query..",
                            "org.example.hexagonaltemplate.domain.mapper..",
                            "org.example.hexagonaltemplate.domain.exception..",
                            "org.example.hexagonaltemplate.domain.ports..")
                    .applicationServices("org.example.hexagonaltemplate.application..")
                    .adapter("web", "org.example.hexagonaltemplate.infrastructure.adapters.in.web..")
                    .adapter("persistence", "org.example.hexagonaltemplate.infrastructure.adapters.out.persistence..")
                    .adapter("config", "org.example.hexagonaltemplate.infrastructure.config..");
}
