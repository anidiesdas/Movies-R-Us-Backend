package de.htw.kbe.user.dto;

import de.htw.kbe.common.config.MoviesRusConfig;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Prüft {@link BirthDate} mit der Uhr und dem Mindestalter aus der Konfiguration. Als CDI-Bean bekommt er beide
 * von Quarkus; er hat keinen Zustand und darf deshalb einmal für alle Prüfungen bestehen. Uhr und Konfiguration
 * holt er erst bei der ersten Prüfung, weil Hibernate Validator ihn schon beim Start anlegt, bevor die
 * Konfiguration bereitsteht.
 */
@ApplicationScoped
public class BirthDateValidator implements ConstraintValidator<BirthDate, LocalDate> {

    /** Frühestes erlaubtes Geburtsdatum. */
    static final LocalDate EARLIEST = LocalDate.of(1900, 1, 1);

    private final Instance<Clock> clock;
    private final Instance<MoviesRusConfig> config;

    /**
     * Erstellt den Validator; Quarkus übergibt die Abhängigkeiten.
     *
     * @param clock  Uhr
     * @param config Zeitzone und Mindestalter
     */
    public BirthDateValidator(Instance<Clock> clock, Instance<MoviesRusConfig> config) {
        this.clock = clock;
        this.config = config;
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        MoviesRusConfig settings = config.get();
        int minAge = settings.auth().minAge();
        LocalDate today = LocalDate.now(clock.get().withZone(ZoneId.of(settings.timeZone())));
        String message = null;
        if (value.isAfter(today)) {
            message = AccountRules.BIRTH_DATE_FUTURE_MESSAGE;
        } else if (value.isBefore(EARLIEST)) {
            message = AccountRules.BIRTH_DATE_INVALID_MESSAGE;
        } else if (value.plusYears(minAge).isAfter(today)) {
            message = String.format(AccountRules.TOO_YOUNG_MESSAGE, minAge);
        }
        if (message == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        return false;
    }
}
