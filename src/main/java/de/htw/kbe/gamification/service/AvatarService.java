package de.htw.kbe.gamification.service;

import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.gamification.dto.AvatarFace;
import de.htw.kbe.gamification.dto.AvatarRequest;
import de.htw.kbe.gamification.dto.AvatarResponse;
import de.htw.kbe.gamification.dto.BadgeKey;
import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.dto.CosmeticResponse;
import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.Avatar;
import de.htw.kbe.gamification.entity.Cosmetic;
import de.htw.kbe.gamification.repository.AvatarRepository;
import de.htw.kbe.gamification.repository.CosmeticRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Avatar zusammenstellen und Cosmetics mit Freischaltstatus.
 *
 * <p>Gespeichert wird nur die Auswahl je Kategorie. Erlaubt sind Teile des Starter-Sets und Teile, die die
 * Person über ihr Level freigeschaltet hat. Der erste gespeicherte Avatar bringt einmalig Erfahrungspunkte,
 * weil er ein Schritt im Onboarding ist.
 */
@ApplicationScoped
public class AvatarService {

    private static final Logger LOG = Logger.getLogger(AvatarService.class);
    private static final String XP_REF = "avatar";
    private static final String NO_AVATAR = "Du hast noch keinen Avatar.";
    private static final String UNKNOWN_PART = "Dieses Teil gibt es nicht.";
    private static final String WRONG_CATEGORY = "Dieses Teil passt nicht in diese Kategorie.";
    private static final String LOCKED_PART = "Dieses Teil ist noch nicht freigeschaltet.";
    private static final String MISSING_PART = "Bitte wähle für jede Kategorie ein Teil.";

    private final AvatarRepository avatars;
    private final CosmeticRepository cosmetics;
    private final XpService xp;
    private final BadgeService badges;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param avatars   Avatare
     * @param cosmetics Cosmetics
     * @param xp        Erfahrungspunkte und Level
     * @param badges    Abzeichen (schalten Teile frei)
     * @param config    Einstellungen
     * @param clock     Uhr
     */
    public AvatarService(AvatarRepository avatars, CosmeticRepository cosmetics, XpService xp, BadgeService badges,
            MoviesRusConfig config, Clock clock) {
        this.avatars = avatars;
        this.cosmetics = cosmetics;
        this.xp = xp;
        this.badges = badges;
        this.config = config;
        this.clock = clock;
    }

    /**
     * Eigener Avatar.
     *
     * @param userId angemeldete Person
     * @return Avatar
     * @throws ResourceNotFoundException wenn noch keiner gespeichert ist
     */
    @Transactional
    public AvatarResponse get(long userId) {
        Avatar avatar = avatars.findByUser(userId).orElseThrow(() -> new ResourceNotFoundException(NO_AVATAR));
        return toResponse(avatar, 0);
    }

    /**
     * Speichert den Avatar. Der erste Avatar bringt einmalig Erfahrungspunkte.
     *
     * @param userId  angemeldete Person
     * @param request Teile je Kategorie
     * @return gespeicherter Avatar mit den gutgeschriebenen Punkten
     * @throws InvalidInputException wenn ein Teil fehlt, unbekannt, falsch einsortiert oder gesperrt ist
     */
    @Transactional
    public AvatarResponse save(long userId, AvatarRequest request) {
        Map<CosmeticCategory, String> parts = request.parts();
        boolean complete = Arrays.stream(CosmeticCategory.values())
                .filter(CosmeticCategory::required)
                .allMatch(parts::containsKey);
        if (!complete) {
            throw new InvalidInputException(MISSING_PART);
        }
        Map<String, Cosmetic> byKey = cosmetics.findByKeys(parts.values()).stream()
                .collect(Collectors.toMap(Cosmetic::getKey, Function.identity()));
        int level = xp.level(userId);
        Set<BadgeKey> earned = badges.earnedKeys(userId);
        Map<String, String> stored = new HashMap<>();
        parts.forEach((category, key) -> {
            Cosmetic cosmetic = byKey.get(key);
            if (cosmetic == null) {
                throw new InvalidInputException(UNKNOWN_PART);
            }
            if (cosmetic.getCategory() != category) {
                throw new InvalidInputException(WRONG_CATEGORY);
            }
            if (!unlocked(cosmetic, level, earned)) {
                throw new InvalidInputException(LOCKED_PART);
            }
            stored.put(category.name(), key);
        });
        Avatar avatar = avatars.findByUser(userId).orElseGet(() -> new Avatar(userId));
        avatar.replaceParts(stored, clock.instant());
        avatar.adjustFace(AvatarFace.complete(request.face()));
        avatars.persist(avatar);
        int awarded = xp.awardOnce(userId, XpSource.AVATAR_CREATED, XP_REF, config.xp().avatarCreated());
        LOG.debugf("Saved avatar of user %d", userId);
        return toResponse(avatar, awarded);
    }

    /**
     * Alle Cosmetics mit Freischaltstatus.
     *
     * @param userId angemeldete Person
     * @return Liste in der Reihenfolge des Seeds
     */
    @Transactional
    public List<CosmeticResponse> cosmetics(long userId) {
        int level = xp.level(userId);
        Set<BadgeKey> earned = badges.earnedKeys(userId);
        return cosmetics.listSorted().stream()
                .map(cosmetic -> new CosmeticResponse(cosmetic.getKey(), cosmetic.getCategory(), cosmetic.getRarity(),
                        cosmetic.getUnlockType(), cosmetic.getUnlockValue(), cosmetic.getUnlockBadge(),
                        unlocked(cosmetic, level, earned)))
                .toList();
    }

    /**
     * Ob ein Teil frei ist: Starter-Set immer, Level-Belohnungen ab ihrem Level, Abzeichen-Teile mit ihrem
     * Abzeichen. Challenges schalten erst mit den Challenges frei.
     *
     * @param cosmetic Teil
     * @param level    aktuelles Level der Person
     * @param earned   Abzeichen der Person
     * @return {@code true}, wenn die Person das Teil benutzen darf
     */
    static boolean unlocked(Cosmetic cosmetic, int level, Set<BadgeKey> earned) {
        return switch (cosmetic.getUnlockType()) {
            case STARTER -> true;
            case LEVEL -> cosmetic.getUnlockValue() != null && level >= cosmetic.getUnlockValue();
            case BADGE -> cosmetic.getUnlockBadge() != null && earned.contains(cosmetic.getUnlockBadge());
            case CHALLENGE -> false;
        };
    }

    private static AvatarResponse toResponse(Avatar avatar, int xpAwarded) {
        Map<CosmeticCategory, String> parts = new EnumMap<>(CosmeticCategory.class);
        avatar.getParts().forEach((category, key) -> parts.put(CosmeticCategory.valueOf(category), key));
        return new AvatarResponse(parts, avatar.getFace(), avatar.getUpdatedAt(),
                xpAwarded);
    }
}
