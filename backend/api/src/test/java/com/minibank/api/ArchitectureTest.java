package com.minibank.api;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Layer rules of the backend (REQ-076, REQ-077). A violation fails the build.
 */
@AnalyzeClasses(packages = "com.minibank", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    /** The domain does not use frameworks, persistence or messaging. */
    @ArchTest
    static final ArchRule domainHasNoFrameworkDependencies = noClasses()
            .that().resideInAPackage("com.minibank.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta..", "javax..", "org.apache.kafka..",
                    "org.postgresql..", "org.flywaydb..", "redis..", "io.lettuce..");

    /** The application layer uses only itself, the domain and the Java library. */
    @ArchTest
    static final ArchRule applicationDependsOnlyOnDomain = classes()
            .that().resideInAPackage("com.minibank.application..")
            .should().onlyDependOnClassesThat().resideInAnyPackage(
                    "com.minibank.application..", "com.minibank.domain..", "java..");

    /** The name of the core banking product appears only in the infrastructure layer. */
    @ArchTest
    static final ArchRule coreBankingProductNameOnlyInInfrastructure = noClasses()
            .that().resideOutsideOfPackage("com.minibank.infrastructure..")
            .should().dependOnClassesThat().haveSimpleNameContaining("Colvir");

    /** There are no cyclic dependencies between the layers. */
    @ArchTest
    static final ArchRule noCyclesBetweenLayers = slices()
            .matching("com.minibank.(*)..")
            .should().beFreeOfCycles();
}
