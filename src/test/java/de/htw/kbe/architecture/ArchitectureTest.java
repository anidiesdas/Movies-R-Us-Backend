package de.htw.kbe.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import java.util.List;

/**
 * Prüft die Schichten aus KONVENTIONEN.md, Abschnitt 2, bei jedem Build.
 */
@AnalyzeClasses(packages = "de.htw.kbe", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String RESOURCE = "..resource..";
    private static final String SERVICE = "..service..";
    private static final String REPOSITORY = "..repository..";
    private static final String ENTITY = "..entity..";
    private static final String CLIENT = "..client..";
    private static final String BASE = "de.htw.kbe.";
    private static final List<String> MODULES = List.of("auth", "user", "catalog", "entry", "group", "stats",
            "discovery", "gamification", "event", "ai", "notification", "social");

    @ArchTest
    static final ArchRule resourcesDoNotUseRepositories = noClasses()
            .that().resideInAPackage(RESOURCE)
            .should().dependOnClassesThat().resideInAPackage(REPOSITORY)
            .allowEmptyShould(true)
            .because("eine Resource greift nur über den Service auf Daten zu");

    @ArchTest
    static final ArchRule resourcesDoNotUseEntities = noClasses()
            .that().resideInAPackage(RESOURCE)
            .should().dependOnClassesThat().resideInAPackage(ENTITY)
            .allowEmptyShould(true)
            .because("Resources geben nur DTOs zurück");

    @ArchTest
    static final ArchRule repositoriesDoNotUseServices = noClasses()
            .that().resideInAPackage(REPOSITORY)
            .should().dependOnClassesThat().resideInAnyPackage(SERVICE, RESOURCE)
            .allowEmptyShould(true)
            .because("Abhängigkeiten zeigen nur nach unten: Resource → Service → Repository");

    @ArchTest
    static final ArchRule commonDoesNotUseModules = noClasses()
            .that().resideInAPackage("de.htw.kbe.common..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "de.htw.kbe.auth..", "de.htw.kbe.user..", "de.htw.kbe.catalog..",
                    "de.htw.kbe.entry..", "de.htw.kbe.group..", "de.htw.kbe.stats..",
                    "de.htw.kbe.discovery..", "de.htw.kbe.gamification..", "de.htw.kbe.event..",
                    "de.htw.kbe.ai..", "de.htw.kbe.notification..", "de.htw.kbe.social..")
            .because("common darf von allen benutzt werden, benutzt aber kein Fachmodul");

    @ArchTest
    static final ArchRule clientsAreOnlyUsedByServices = classes()
            .that().resideInAPackage(CLIENT)
            .should().onlyBeAccessed().byClassesThat().resideInAnyPackage(SERVICE, CLIENT)
            .allowEmptyShould(true)
            .because("externe Dienste werden nur aus Services aufgerufen");

    @ArchTest
    static final ArchRule modulesDoNotUseForeignEntitiesOrRepositories = CompositeArchRule.of(MODULES.stream()
            .map(module -> (ArchRule) noClasses()
                    .that().resideOutsideOfPackage(BASE + module + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            BASE + module + ".entity..", BASE + module + ".repository..")
                    .allowEmptyShould(true)
                    .because("Module sprechen nur über Services und Events miteinander"))
            .toList());

    @ArchTest
    static final ArchRule servicesDoNotReturnEntities = noMethods()
            .that().areDeclaredInClassesThat().resideInAPackage(SERVICE)
            .and().arePublic()
            .should().haveRawReturnType(resideInAPackage(ENTITY))
            .allowEmptyShould(true)
            .because("Entities verlassen nie das Modul; Services geben DTOs zurück");

    @ArchTest
    static final ArchRule entitiesDoNotUseUpperLayers = noClasses()
            .that().resideInAPackage(ENTITY)
            .should().dependOnClassesThat().resideInAnyPackage(SERVICE, RESOURCE, REPOSITORY, CLIENT)
            .allowEmptyShould(true)
            .because("Entities sind die unterste Schicht");

    @ArchTest
    static final ArchRule servicesDoNotUseResources = noClasses()
            .that().resideInAPackage(SERVICE)
            .should().dependOnClassesThat().resideInAPackage(RESOURCE)
            .allowEmptyShould(true)
            .because("Abhängigkeiten zeigen nur nach unten: Resource → Service → Repository");

    @ArchTest
    static final ArchRule noSystemOut = noClasses()
            .should().accessField(System.class, "out")
            .orShould().accessField(System.class, "err")
            .because("Logging nur über org.jboss.logging.Logger (KONVENTIONEN.md 4)");

    @ArchTest
    static final ArchRule allClassesInBasePackage = classes()
            .should().resideInAPackage("de.htw.kbe..")
            .because("alle Klassen liegen unter de.htw.kbe");
}
