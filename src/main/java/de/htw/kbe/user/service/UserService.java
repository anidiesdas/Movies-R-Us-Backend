package de.htw.kbe.user.service;

import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.UnauthenticatedException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.user.dto.AccountRules;
import de.htw.kbe.user.dto.UserPublicResponse;
import de.htw.kbe.user.dto.UserResponse;
import de.htw.kbe.user.dto.UserSummaryResponse;
import de.htw.kbe.user.dto.UserUpdateRequest;
import de.htw.kbe.user.entity.User;
import de.htw.kbe.user.event.UserDeletionRequestedEvent;
import de.htw.kbe.user.event.UserPasswordChangedEvent;
import de.htw.kbe.user.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Konten: anlegen, Anmeldedaten prüfen (mit Sperre), Profil, Passwort und Löschen.
 *
 * <p>Die Tabelle {@code users} gehört diesem Modul. {@code auth} bekommt von hier nur DTOs und
 * kümmert sich selbst um die Tokens.
 */
@ApplicationScoped
public class UserService {

    /** Immer dieselbe Meldung, damit niemand erfährt, ob es eine E-Mail-Adresse gibt. */
    public static final String LOGIN_FAILED = "E-Mail oder Passwort falsch.";

    private static final Logger LOG = Logger.getLogger(UserService.class);
    private static final String NOT_FOUND = "Dieses Konto gibt es nicht.";
    private static final String PROFILE_NOT_FOUND = "Diese Person gibt es nicht.";
    private static final int MIN_SEARCH_LENGTH = 2;
    private static final int MAX_SEARCH_RESULTS = 20;
    private static final String SEARCH_CHARACTERS = "[a-z0-9._]+";
    private static final String WRONG_PASSWORD = "Das Passwort ist falsch.";

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Event<UserDeletionRequestedEvent> deletionRequested;
    private final Event<UserPasswordChangedEvent> passwordChanged;
    private final Clock clock;
    private final int maxFailedLogins;
    private final Duration lockDuration;
    private final String defaultCountry;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param users             Konten
     * @param hasher            BCrypt
     * @param deletionRequested Event vor dem Löschen eines Kontos
     * @param passwordChanged   Event nach einer Passwortänderung
     * @param clock             Uhr
     * @param config            Einstellungen für Sperre und Standardland
     */
    public UserService(UserRepository users, PasswordHasher hasher,
            Event<UserDeletionRequestedEvent> deletionRequested, Event<UserPasswordChangedEvent> passwordChanged,
            Clock clock, MoviesRusConfig config) {
        this.users = users;
        this.hasher = hasher;
        this.deletionRequested = deletionRequested;
        this.passwordChanged = passwordChanged;
        this.clock = clock;
        this.maxFailedLogins = config.auth().maxFailedLogins();
        this.lockDuration = Duration.ofMinutes(config.auth().lockMinutes());
        this.defaultCountry = config.tmdb().defaultRegion();
    }

    /**
     * Legt ein Konto an. Die E-Mail-Adresse wird klein geschrieben, das Passwort nur als Hash gespeichert.
     *
     * @param email       E-Mail-Adresse
     * @param password    Passwort im Klartext
     * @param username    Nutzername, wird klein geschrieben
     * @return das neue Profil
     * @throws ConflictException wenn es die E-Mail-Adresse oder den Nutzernamen schon gibt
     */
    @Transactional
    public UserResponse register(String email, String password, String username) {
        String normalized = normalizeEmail(email);
        if (users.findByEmail(normalized).isPresent()) {
            throw new ConflictException("Mit dieser E-Mail-Adresse gibt es schon ein Konto.");
        }
        String name = normalizeUsername(username);
        if (users.findByUsername(name).isPresent()) {
            throw new ConflictException(AccountRules.USERNAME_TAKEN_MESSAGE);
        }
        User user = new User(normalized, hasher.hash(password), name, defaultCountry);
        users.persist(user);
        users.flush();
        LOG.infof("Registered user %d", user.getId());
        return toResponse(user);
    }

    /**
     * Prüft E-Mail-Adresse und Passwort. Nach zu vielen Fehlversuchen ist das Konto eine Weile
     * gesperrt. Fehlversuche werden auch gespeichert, wenn die Anmeldung scheitert.
     *
     * @param email    E-Mail-Adresse
     * @param password Passwort im Klartext
     * @return das Profil der angemeldeten Person
     * @throws UnauthenticatedException immer mit {@link #LOGIN_FAILED}, egal warum
     */
    @Transactional(dontRollbackOn = UnauthenticatedException.class)
    public UserResponse authenticate(String email, String password) {
        User user = users.findByEmail(normalizeEmail(email)).orElse(null);
        if (user == null) {
            hasher.simulateCheck(password);
            throw new UnauthenticatedException(LOGIN_FAILED);
        }
        Instant now = clock.instant();
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            hasher.simulateCheck(password);
            throw new UnauthenticatedException(LOGIN_FAILED);
        }
        if (!hasher.matches(password, user.getPasswordHash())) {
            registerFailedLogin(user, now);
            throw new UnauthenticatedException(LOGIN_FAILED);
        }
        user.setFailedLogins(0);
        user.setLockedUntil(null);
        return toResponse(user);
    }

    /**
     * Das Profil einer Person.
     *
     * @param userId Nutzer-ID
     * @return Profil
     * @throws ResourceNotFoundException wenn es das Konto nicht mehr gibt
     */
    @Transactional
    public UserResponse getProfile(long userId) {
        return toResponse(find(userId));
    }

    /**
     * Ändert Nutzername, Land und eigene Streamingdienste.
     *
     * @param userId  Nutzer-ID
     * @param request neue Werte
     * @return geändertes Profil
     * @throws ConflictException wenn eine andere Person den Nutzernamen schon hat
     */
    @Transactional
    public UserResponse updateProfile(long userId, UserUpdateRequest request) {
        User user = find(userId);
        String name = normalizeUsername(request.username());
        if (users.findByUsername(name).filter(other -> !other.getId().equals(user.getId())).isPresent()) {
            throw new ConflictException(AccountRules.USERNAME_TAKEN_MESSAGE);
        }
        user.setUsername(name);
        user.setCountry(request.country());
        user.setStreamingServices(request.streamingServices().stream().distinct().sorted().toArray(Integer[]::new));
        if (request.bio() != null) {
            user.setBio(request.bio().strip());
        }
        return toResponse(user);
    }

    /**
     * Ändert das Passwort und beendet alle Sitzungen (Event für {@code auth}).
     *
     * @param userId          Nutzer-ID
     * @param currentPassword bisheriges Passwort
     * @param newPassword     neues Passwort
     * @throws InvalidInputException wenn das bisherige Passwort falsch ist
     */
    @Transactional
    public void changePassword(long userId, String currentPassword, String newPassword) {
        User user = find(userId);
        if (!hasher.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidInputException("Das bisherige Passwort ist falsch.");
        }
        user.setPasswordHash(hasher.hash(newPassword));
        passwordChanged.fire(new UserPasswordChangedEvent(userId));
    }

    /**
     * Löscht ein Konto mit allen personenbezogenen Daten. Andere Module räumen über
     * {@link UserDeletionRequestedEvent} auf, den Rest löscht die Datenbank per {@code on delete cascade}.
     *
     * @param userId   Nutzer-ID
     * @param password Passwort zur Bestätigung
     * @throws InvalidInputException wenn das Passwort falsch ist
     */
    @Transactional
    public void deleteAccount(long userId, String password) {
        User user = find(userId);
        if (!hasher.matches(password, user.getPasswordHash())) {
            throw new InvalidInputException(WRONG_PASSWORD);
        }
        deletionRequested.fire(new UserDeletionRequestedEvent(userId));
        users.delete(user);
        LOG.infof("Deleted user %d", userId);
    }

    /**
     * Prüft, ob ein Nutzername frei ist, z. B. während der Registrierung.
     *
     * @param username gewünschter Nutzername
     * @return {@code true}, wenn er erlaubt ist und noch niemand ihn hat
     */
    @Transactional
    public boolean isUsernameAvailable(String username) {
        String name = normalizeUsername(username);
        return name.matches(AccountRules.USERNAME_PATTERN) && users.findByUsername(name).isEmpty();
    }

    /**
     * Sucht Personen nach Nutzernamen, z. B. um Freunde zu finden. Ein @ vor dem Suchbegriff wird ignoriert;
     * Begriffe unter {@value #MIN_SEARCH_LENGTH} Zeichen oder mit unerlaubten Zeichen ergeben keine Treffer.
     *
     * @param query Suchbegriff
     * @return bis zu {@value #MAX_SEARCH_RESULTS} Treffer, Namen mit diesem Anfang zuerst
     */
    @Transactional
    public List<UserSummaryResponse> searchUsers(String query) {
        String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (term.startsWith("@")) {
            term = term.substring(1);
        }
        if (term.length() < MIN_SEARCH_LENGTH || !term.matches(SEARCH_CHARACTERS)) {
            return List.of();
        }
        return users.searchByUsername(term, MAX_SEARCH_RESULTS).stream()
                .map(user -> new UserSummaryResponse(user.getId(), user.getUsername()))
                .toList();
    }

    /**
     * Öffentliche Angaben einer Person fürs Profil, ohne E-Mail-Adresse.
     *
     * @param username Nutzername, mit oder ohne @, in beliebiger Schreibweise
     * @return Angaben der Person
     * @throws ResourceNotFoundException wenn es den Nutzernamen nicht gibt
     */
    @Transactional
    public UserPublicResponse findPublic(String username) {
        String name = normalizeUsername(username);
        if (name.startsWith("@")) {
            name = name.substring(1);
        }
        return users.findByUsername(name)
                .map(user -> new UserPublicResponse(user.getId(), user.getUsername(), user.getBio(),
                        user.getCreatedAt()))
                .orElseThrow(() -> new ResourceNotFoundException(PROFILE_NOT_FOUND));
    }

    /**
     * Nutzernamen mehrerer Personen, z. B. für Mitgliederlisten.
     *
     * @param userIds Nutzer-IDs
     * @return Nutzername je Nutzer-ID; gelöschte Konten fehlen
     */
    @Transactional
    public Map<Long, String> findUsernames(Collection<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return users.list("id in ?1", userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));
    }

    /**
     * Schreibt einen Nutzernamen so, wie er gespeichert wird: ohne Leerzeichen am Rand, klein. Das @ zeigt nur
     * die App davor an; in der Eingabe ist es nicht erlaubt.
     *
     * @param username Eingabe
     * @return gespeicherte Form
     */
    public static String normalizeUsername(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private void registerFailedLogin(User user, Instant now) {
        int failed = user.getFailedLogins() + 1;
        if (failed >= maxFailedLogins) {
            user.setFailedLogins(0);
            user.setLockedUntil(now.plus(lockDuration));
            LOG.infof("Locked user %d after %d failed logins", user.getId(), failed);
        } else {
            user.setFailedLogins(failed);
        }
    }

    private User find(long userId) {
        return users.findByIdOptional(userId).orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static UserResponse toResponse(User user) {
        List<Integer> services = user.getStreamingServices() == null ? List.of()
                : Arrays.asList(user.getStreamingServices());
        return new UserResponse(user.getId(), user.getEmail(), user.getUsername(), user.getCountry(),
                List.copyOf(services), user.getBio(), user.getCreatedAt());
    }
}
