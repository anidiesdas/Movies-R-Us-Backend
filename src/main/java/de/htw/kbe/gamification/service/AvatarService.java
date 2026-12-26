package de.htw.kbe.gamification.service;

import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.gamification.dto.AvatarFace;
import de.htw.kbe.gamification.dto.AvatarRequest;
import de.htw.kbe.gamification.dto.AvatarResponse;
import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.dto.CosmeticResponse;
import de.htw.kbe.gamification.dto.MilestoneSummaryResponse;
import de.htw.kbe.gamification.dto.MilestoneType;
import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.Avatar;
import de.htw.kbe.gamification.entity.Cosmetic;
import de.htw.kbe.gamification.entity.Milestone;
import de.htw.kbe.gamification.repository.AvatarRepository;
import de.htw.kbe.gamification.repository.CosmeticImageRepository;
import de.htw.kbe.gamification.repository.CosmeticRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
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
 * <p>Gespeichert werden nur die Auswahl je Kategorie und die Haut- und Haarfarbe, mit denen die App die
 * Teile färbt. Erlaubt sind eingeschaltete Teile des Starter-Sets und
 * Teile, die die Person mit einem Meilenstein freigeschaltet hat. Ein Teil, das das Team ausschaltet, darf
 * behalten, wer es schon trägt. Der erste gespeicherte Avatar bringt einmalig Erfahrungspunkte,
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
    private static final String NO_HAIR_BACK = "Zu dieser Frisur passen keine Haare hinten.";

    private final AvatarRepository avatars;
    private final CosmeticRepository cosmetics;
    private final CosmeticImageRepository images;
    private final XpService xp;
    private final BadgeService badges;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param avatars   Avatare
     * @param cosmetics Cosmetics
     * @param images    hochgeladene Bilder der Cosmetics
     * @param xp        Erfahrungspunkte und Level
     * @param badges    erreichte Meilensteine (schalten Teile frei)
     * @param config    Einstellungen
     * @param clock     Uhr
     */
    public AvatarService(AvatarRepository avatars, CosmeticRepository cosmetics, CosmeticImageRepository images,
            XpService xp, BadgeService badges, MoviesRusConfig config, Clock clock) {
        this.avatars = avatars;
        this.cosmetics = cosmetics;
        this.images = images;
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
     * Avatare mehrerer Personen, z. B. für Profile und Freundeslisten.
     *
     * @param userIds Personen
     * @return Avatar je Nutzer-ID; Personen ohne Avatar fehlen
     */
    @Transactional
    public Map<Long, AvatarResponse> findAll(Collection<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return avatars.list("userId in ?1", userIds).stream()
                .collect(Collectors.toMap(Avatar::getUserId, avatar -> toResponse(avatar, 0)));
    }

    /**
     * Speichert den Avatar. Der erste Avatar bringt einmalig Erfahrungspunkte.
     *
     * @param userId  angemeldete Person
     * @param request Teile je Kategorie, Haut- und Haarfarbe
     * @return gespeicherter Avatar mit den gutgeschriebenen Punkten
     * @throws InvalidInputException wenn ein Teil fehlt, unbekannt, falsch einsortiert oder gesperrt ist oder
     *                               die Frisur keine Haare hinten zulässt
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
        Avatar avatar = avatars.findByUser(userId).orElseGet(() -> new Avatar(userId));
        Map<String, String> stored = checkedParts(userId, parts, avatar.getParts());
        avatar.replaceParts(stored, clock.instant());
        avatar.color(request.skinTone(), request.hairColor(), request.eyeColor());
        avatar.adjustFace(AvatarFace.complete(request.face()));
        avatars.persist(avatar);
        int awarded = xp.awardOnce(userId, XpSource.AVATAR_CREATED, XP_REF, config.xp().avatarCreated());
        LOG.debugf("Saved avatar of user %d", userId);
        return toResponse(avatar, awarded);
    }

    /**
     * Prüft Teile je Kategorie: Jedes Teil muss es geben, in seine Kategorie passen und freigeschaltet sein; wer
     * ein Teil schon trägt, darf es behalten, auch wenn es inzwischen ausgeschaltet ist. Eine kurze Frisur lässt
     * keine Haare hinten zu.
     *
     * @param userId angemeldete Person
     * @param parts  Schlüssel des Cosmetics je Kategorie
     * @param worn   Teile des gespeicherten Avatars je Name der Kategorie
     * @return Schlüssel je Name der Kategorie, so wie sie gespeichert werden
     * @throws InvalidInputException wenn ein Teil unbekannt, falsch einsortiert oder gesperrt ist oder die Frisur
     *                               keine Haare hinten zulässt
     */
    Map<String, String> checkedParts(long userId, Map<CosmeticCategory, String> parts, Map<String, String> worn) {
        Map<String, Cosmetic> byKey = cosmetics.findByKeys(parts.values()).stream()
                .collect(Collectors.toMap(Cosmetic::getKey, Function.identity()));
        int level = xp.level(userId);
        Set<String> earned = badges.earnedKeys(userId);
        Map<String, String> stored = new HashMap<>();
        parts.forEach((category, key) -> {
            Cosmetic cosmetic = byKey.get(key);
            if (cosmetic == null) {
                throw new InvalidInputException(UNKNOWN_PART);
            }
            if (cosmetic.getCategory() != category) {
                throw new InvalidInputException(WRONG_CATEGORY);
            }
            boolean alreadyWorn = key.equals(worn.get(category.name()));
            if (!alreadyWorn && !(cosmetic.isEnabled() && unlocked(cosmetic, level, earned))) {
                throw new InvalidInputException(LOCKED_PART);
            }
            stored.put(category.name(), key);
        });
        Cosmetic front = byKey.get(parts.get(CosmeticCategory.HAIR_FRONT));
        if (front != null && front.isBlockingHairBack() && parts.containsKey(CosmeticCategory.HAIR_BACK)) {
            throw new InvalidInputException(NO_HAIR_BACK);
        }
        return stored;
    }

    /**
     * Teile des gespeicherten Avatars.
     *
     * @param userId angemeldete Person
     * @return Schlüssel je Name der Kategorie, leer ohne Avatar
     */
    Map<String, String> wornParts(long userId) {
        return avatars.findByUser(userId).map(Avatar::getParts).orElse(Map.of());
    }

    /**
     * Alle eingeschalteten Cosmetics mit Freischaltstatus.
     *
     * @param userId angemeldete Person
     * @return Liste nach Ebene und der Reihenfolge aus der Verwaltung
     */
    @Transactional
    public List<CosmeticResponse> cosmetics(long userId) {
        int level = xp.level(userId);
        Set<String> earned = badges.earnedKeys(userId);
        Map<Long, Instant> versions = images.versions();
        return cosmetics.listSorted().stream()
                .filter(Cosmetic::isEnabled)
                .map(cosmetic -> new CosmeticResponse(cosmetic.getKey(), cosmetic.getCategory(), cosmetic.getRarity(),
                        cosmetic.getUnlockType(), summary(cosmetic.getMilestone()), cosmetic.getNameDe(),
                        cosmetic.getNameEn(), imageUrl(cosmetic.getKey(), versions.get(cosmetic.getId())),
                        unlocked(cosmetic, level, earned), cosmetic.isBlockingHairBack(),
                        cosmetic.getHairTraits(), cosmetic.getPlacement()))
                .toList();
    }

    /**
     * Pfad zum hochgeladenen Bild eines Teils, mit Version, damit der Browser ein neues Bild sofort lädt.
     *
     * @param key       Schlüssel des Teils
     * @param updatedAt letzte Änderung des Bildes oder {@code null}, wenn es keines gibt
     * @return Pfad oder {@code null}
     */
    static String imageUrl(String key, Instant updatedAt) {
        return updatedAt == null ? null : "/api/cosmetics/" + key + "/image?v=" + updatedAt.toEpochMilli();
    }

    /**
     * Ob ein Teil frei ist: Starter-Set immer, Meilenstein-Teile mit ihrem erreichten Meilenstein.
     * „Level erreicht“ gilt sofort ab dem Level, auch bevor der Meilenstein gespeichert ist. Challenges schalten
     * erst mit den Challenges frei.
     *
     * @param cosmetic Teil
     * @param level    aktuelles Level der Person
     * @param earned   Schlüssel der erreichten Meilensteine
     * @return {@code true}, wenn die Person das Teil benutzen darf
     */
    static boolean unlocked(Cosmetic cosmetic, int level, Set<String> earned) {
        Milestone milestone = cosmetic.getMilestone();
        return switch (cosmetic.getUnlockType()) {
            case STARTER -> true;
            case MILESTONE -> milestone != null && (earned.contains(milestone.getKey())
                    || milestone.isEnabled() && milestone.getType() == MilestoneType.LEVEL_REACHED
                    && level >= milestone.getTarget());
            case CHALLENGE -> false;
        };
    }

    private static MilestoneSummaryResponse summary(Milestone milestone) {
        return milestone == null ? null : new MilestoneSummaryResponse(milestone.getKey(), milestone.getType(),
                milestone.getTarget(), milestone.getNameDe(), milestone.getNameEn());
    }

    private static AvatarResponse toResponse(Avatar avatar, int xpAwarded) {
        Map<CosmeticCategory, String> parts = new EnumMap<>(CosmeticCategory.class);
        avatar.getParts().forEach((category, key) -> parts.put(CosmeticCategory.valueOf(category), key));
        return new AvatarResponse(parts, avatar.getSkinTone(), avatar.getHairColor(), avatar.getEyeColor(),
                avatar.getFace(), avatar.getUpdatedAt(), xpAwarded);
    }
}
