package de.htw.kbe.user.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Ein Geburtsdatum: nicht in der Zukunft (Tag in {@code moviesrus.time-zone}), nicht vor 1900 und mindestens
 * {@code moviesrus.auth.min-age} Jahre her. {@code null} prüft {@code @NotNull}.
 */
@Documented
@Constraint(validatedBy = BirthDateValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface BirthDate {

    /**
     * Meldung, wenn keine genauere passt.
     *
     * @return Meldung
     */
    String message() default AccountRules.BIRTH_DATE_INVALID_MESSAGE;

    /**
     * Gruppen der Bean Validation.
     *
     * @return Gruppen
     */
    Class<?>[] groups() default {};

    /**
     * Zusatzdaten der Bean Validation.
     *
     * @return Zusatzdaten
     */
    Class<? extends Payload>[] payload() default {};
}
