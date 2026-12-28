package de.htw.kbe.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.properties.HasAnnotations;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.OPTIONS;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import java.lang.annotation.Annotation;
import java.util.List;

/**
 * Prüft die Schichten aus KONVENTIONEN.md, Abschnitt 2, bei jedem Build.
 */
@AnalyzeClasses(packages = "de.htw.kbe", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String RESOURCE = "..resource..";
    private static final String SERVICE = "..service..";
    private static final String BASE = "de.htw.kbe.";
    private static final List<Class<? extends Annotation>> ACCESS_ANNOTATIONS = List.of(PermitAll.class,
            Authenticated.class, RolesAllowed.class, DenyAll.class);
    private static final List<Class<? extends Annotation>> HTTP_METHODS = List.of(GET.class, POST.class,
            PUT.class, DELETE.class, PATCH.class, HEAD.class, OPTIONS.class);
    private static final List<String> MODULES = List.of("auth", "user", "catalog", "entry", "group", "stats",
            "discovery", "gamification", "event", "ai", "notification");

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
                    "de.htw.kbe.ai..", "de.htw.kbe.notification..")
            .because("common darf von allen benutzt werden, benutzt aber kein Fachmodul");

    @ArchTest
    static final ArchRule clientsAreOnlyUsedByServices = classes()
            .that().resideInAPackage("..client..")
            .should().onlyBeAccessed().byClassesThat().resideInAnyPackage(SERVICE, "..client..")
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
            .should().haveRawReturnType(resideInAPackage("..entity.."))
            .allowEmptyShould(true)
            .because("Entities verlassen nie das Modul; Services geben DTOs zurück");

    @ArchTest
    static final ArchRule endpointsDeclareAccess = classes()
            .that().resideInAPackage("de.htw.kbe..resource..")
            .and().areAnnotatedWith(Path.class)
            .should(declareAccessOnClassOrEveryEndpoint())
            .allowEmptyShould(true)
            .because("ein Endpunkt ohne Annotation wäre unbemerkt öffentlich");

    @ArchTest
    static final ArchRule allClassesInBasePackage = classes()
            .should().resideInAPackage("de.htw.kbe..")
            .because("alle Klassen liegen unter de.htw.kbe");

    private static ArchCondition<JavaClass> declareAccessOnClassOrEveryEndpoint() {
        return new ArchCondition<>("@PermitAll, @Authenticated, @RolesAllowed oder @DenyAll tragen") {
            @Override
            public void check(JavaClass resource, ConditionEvents events) {
                if (hasAccessAnnotation(resource)) {
                    return;
                }
                resource.getMethods().stream()
                        .filter(ArchitectureTest::isEndpoint)
                        .filter(method -> !hasAccessAnnotation(method))
                        .forEach(method -> events.add(SimpleConditionEvent.violated(method,
                                method.getFullName() + " hat keine Sicherheitsannotation")));
            }
        };
    }

    private static boolean isEndpoint(JavaMethod method) {
        return HTTP_METHODS.stream().anyMatch(method::isAnnotatedWith) || method.isAnnotatedWith(Path.class);
    }

    private static boolean hasAccessAnnotation(HasAnnotations<?> element) {
        return ACCESS_ANNOTATIONS.stream().anyMatch(element::isAnnotatedWith);
    }
}
