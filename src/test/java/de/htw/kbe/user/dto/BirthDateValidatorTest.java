package de.htw.kbe.user.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.htw.kbe.common.config.MoviesRusConfig;
import jakarta.enterprise.inject.Instance;
import jakarta.validation.ConstraintValidatorContext;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BirthDateValidatorTest {

    /** 27.12.2026, 23:30 in Berlin, in UTC noch 22:30: der Tag zählt nach Berlin. */
    private static final Instant NOW = Instant.parse("2026-12-27T22:30:00Z");

    private BirthDateValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        MoviesRusConfig config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        when(config.timeZone()).thenReturn("Europe/Berlin");
        when(config.auth().minAge()).thenReturn(16);
        validator = new BirthDateValidator(instanceOf(Clock.fixed(NOW, ZoneOffset.UTC)), instanceOf(config));
        context = mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);
    }

    @SuppressWarnings("unchecked")
    private static <T> Instance<T> instanceOf(T value) {
        Instance<T> instance = mock(Instance.class);
        when(instance.get()).thenReturn(value);
        return instance;
    }

    @Test
    void isValid_withoutDate_leavesItToNotNull() {
        assertTrue(validator.isValid(null, context));
    }

    @Test
    void isValid_onSixteenthBirthday_isAllowed() {
        assertTrue(validator.isValid(LocalDate.of(2010, 12, 27), context));
    }

    @Test
    void isValid_oneDayBeforeSixteenthBirthday_reportsMinimumAge() {
        assertFalse(validator.isValid(LocalDate.of(2010, 12, 28), context));
        verify(context).buildConstraintViolationWithTemplate("Du musst mindestens 16 Jahre alt sein.");
    }

    @Test
    void isValid_inTheFuture_reportsFuture() {
        assertFalse(validator.isValid(LocalDate.of(2026, 12, 28), context));
        verify(context).buildConstraintViolationWithTemplate(AccountRules.BIRTH_DATE_FUTURE_MESSAGE);
    }

    @Test
    void isValid_onFirstOfJanuary1900_isAllowed() {
        assertTrue(validator.isValid(LocalDate.of(1900, 1, 1), context));
    }

    @Test
    void isValid_before1900_reportsInvalidDate() {
        assertFalse(validator.isValid(LocalDate.of(1899, 12, 31), context));
        verify(context).buildConstraintViolationWithTemplate(AccountRules.BIRTH_DATE_INVALID_MESSAGE);
    }

    @Test
    void isValid_reportsOnlyItsOwnMessage() {
        validator.isValid(LocalDate.of(2026, 12, 28), context);
        verify(context).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(AccountRules.BIRTH_DATE_INVALID_MESSAGE);
    }
}
