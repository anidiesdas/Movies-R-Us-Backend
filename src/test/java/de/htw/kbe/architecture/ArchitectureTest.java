package de.htw.kbe.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Prüft die Schichten aus KONVENTIONEN.md, Abschnitt 2, bei jedem Build.
 */
@AnalyzeClasses(packages = "de.htw.kbe", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String RESOURCE = "..resource..";

    @ArchTest
    static final ArchRule resourcesDoNotUseRepositories = noClasses()
            .that().resideInAPackage(RESOURCE)
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .allowEmptyShould(true)
            .because("eine Resource greift nur über den Service auf Daten zu");

    @ArchTest
    static final ArchRule resourcesDoNotUseEntities = noClasses()
            .that().resideInAPackage(RESOURCE)
            .should().dependOnClassesThat().resideInAPackage("..entity..")
            .allowEmptyShould(true)
            .because("Resources geben nur DTOs zurück");

    @ArchTest
    static final ArchRule repositoriesDoNotUseServices = noClasses()
            .that().resideInAPackage("..repository..")
            .should().dependOnClassesThat().resideInAnyPackage("..service..", RESOURCE)
            .allowEmptyShould(true)
            .because("Abhängigkeiten zeigen nur nach unten: Resource → Service → Repository");

    @ArchTest
    static final ArchRule commonDoesNotUseModules = noClasses()
            .that().resideInAPackage("de.htw.kbe.common..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "de.htw.kbe.auth..", "de.htw.kbe.user..", "de.htw.kbe.catalog..",
                    "de.htw.kbe.entry..", "de.htw.kbe.group..", "de.htw.kbe.stats..",
                    "de.htw.kbe.discovery..", "de.htw.kbe.gamification..", "de.htw.kbe.event..",
                    "de.htw.kbe.ai..", "de.htw.kbe.notification..")
            .because("common darf von allen benutzt werden, benutzt aber kein Fachmodul");

    @ArchTest
    static final ArchRule clientsAreOnlyUsedByServices = classes()
            .that().resideInAPackage("..client..")
            .should().onlyBeAccessed().byClassesThat().resideInAnyPackage("..service..", "..client..")
            .allowEmptyShould(true)
            .because("externe Dienste werden nur aus Services aufgerufen");

    @ArchTest
    static final ArchRule allClassesInBasePackage = classes()
            .should().resideInAPackage("de.htw.kbe..")
            .because("alle Klassen liegen unter de.htw.kbe");
}
