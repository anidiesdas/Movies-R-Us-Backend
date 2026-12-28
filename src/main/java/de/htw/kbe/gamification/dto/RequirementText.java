package de.htw.kbe.gamification.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Size;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Voraussetzung eines Meilensteins: höchstens 200 Zeichen, darf fehlen.
 */
@Documented
@Constraint(validatedBy = {})
@Size(max = RequirementText.MAX_LENGTH)
@ReportAsSingleViolation
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirementText {

    /** Höchstens so viele Zeichen. */
    int MAX_LENGTH = 200;

    /**
     * Meldung bei zu langem Text.
     *
     * @return Meldung
     */
    String message() default "Eine Voraussetzung darf höchstens 200 Zeichen lang sein.";

    /**
     * Validierungsgruppen.
     *
     * @return Gruppen
     */
    Class<?>[] groups() default {};

    /**
     * Zusatzangaben für die Validierung.
     *
     * @return Zusatzangaben
     */
    Class<? extends Payload>[] payload() default {};
}
