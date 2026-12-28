package de.htw.kbe.user.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Ein Vor- oder Nachname: Pflicht, höchstens 50 Zeichen, beginnt mit einem Buchstaben und enthält sonst nur
 * Buchstaben, Leerzeichen, Bindestriche, Punkte und Apostrophe ({@link AccountRules#NAME_PATTERN}). Jede Regel
 * meldet ihren eigenen Fehler.
 */
@Documented
@NotBlank(message = AccountRules.REQUIRED_MESSAGE)
@Size(max = AccountRules.NAME_MAX, message = AccountRules.NAME_MESSAGE)
@Pattern(regexp = AccountRules.NAME_PATTERN, message = AccountRules.NAME_MESSAGE)
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface PersonName {

    /**
     * Meldung; jede Regel oben meldet ihre eigene, deshalb wird diese nie gezeigt.
     *
     * @return Meldung
     */
    String message() default AccountRules.NAME_MESSAGE;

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
