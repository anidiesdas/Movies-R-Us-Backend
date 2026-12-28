package de.htw.kbe.gamification.service;

import de.htw.kbe.common.ConflictException;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Avatare zusammenstellen und Cosmetics mit Freischaltstatus.
 *
 * <p>Eine Person kann mehrere Avatare speichern. Genau einer ist aktiv und ist ihr Profilbild; wer einen Avatar
 * speichert, macht ihn damit zum Profilbild. Den aktiven Avatar kann man nicht löschen. Änderungen derselben Person
 * laufen nacheinander, damit Höchstzahl und „genau ein aktiver“ auch bei doppelten Klicks gelten.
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
    private static final String NOT_FOUND = "Diesen Avatar gibt es nicht.";
    private static final String TOO_MANY = "Du kannst höchstens %d Avatare speichern.";
    private static final String ACTIVE_NOT_DELETABLE =
            "Deinen aktiven Avatar kannst du nicht löschen. Wähle vorher einen anderen als Profilbild.";
    private static final String NOTHING_SELECTED = "Bitte wähle mindestens einen Avatar aus.";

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
     * Speichert den aktiven Avatar; ohne Avatar entsteht der erste. Der erste Avatar bringt einmalig
     * Erfahrungspunkte.
     *
     * @param userId  angemeldete Person
     * @param request Teile je Kategorie, Haut- und Haarfarbe
     * @return gespeicherter Avatar mit den gutgeschriebenen Punkten
     * @throws InvalidInputException wenn ein Teil fehlt, unbekannt, falsch einsortiert oder gesperrt ist oder
     *                               die Frisur keine Haare hinten zulässt
     */
    @Transactional
    public AvatarResponse save(long userId, AvatarRequest request) {
        avatars.lockForUser(userId);
        Avatar avatar = avatars.findByUser(userId).orElseGet(() -> {
            Avatar first = new Avatar(userId);
            first.setActive(true);
            return first;
        });
        return store(userId, avatar, request);
    }

    /**
     * Alle eigenen Avatare.
     *
     * @param userId angemeldete Person
     * @return Avatare in der Reihenfolge, in der sie entstanden sind
     */
    @Transactional
    public List<AvatarResponse> list(long userId) {
        return avatars.listByUser(userId).stream().map(avatar -> toResponse(avatar, 0)).toList();
    }

    /**
     * Speichert einen weiteren Avatar und macht ihn zum Profilbild.
     *
     * @param userId  angemeldete Person
     * @param request Teile je Kategorie, Haut- und Haarfarbe
     * @return neuer Avatar mit den gutgeschriebenen Punkten (nur beim allerersten)
     * @throws InvalidInputException wenn ein Teil fehlt, unbekannt, falsch einsortiert oder gesperrt ist
     * @throws ConflictException     wenn schon die Höchstzahl an Avataren gespeichert ist
     */
    @Transactional
    public AvatarResponse create(long userId, AvatarRequest request) {
        avatars.lockForUser(userId);
        int max = config.avatar().maxAvatars();
        if (avatars.countByUser(userId) >= max) {
            throw new ConflictException(TOO_MANY.formatted(max));
        }
        Avatar avatar = new Avatar(userId);
        checkComplete(request.parts());
        Map<String, String> stored = checkedParts(userId, request.parts(), Map.of());
        makeActive(userId, avatar);
        return store(userId, avatar, request, stored);
    }

    /**
     * Ändert einen eigenen Avatar und macht ihn zum Profilbild.
     *
     * @param userId  angemeldete Person
     * @param id      ID des Avatars
     * @param request Teile je Kategorie, Haut- und Haarfarbe
     * @return gespeicherter Avatar
     * @throws ResourceNotFoundException wenn es den Avatar nicht gibt oder er jemand anderem gehört
     * @throws InvalidInputException     wenn ein Teil fehlt, unbekannt, falsch einsortiert oder gesperrt ist
     */
    @Transactional
    public AvatarResponse update(long userId, long id, AvatarRequest request) {
        avatars.lockForUser(userId);
        Avatar avatar = own(userId, id);
        checkComplete(request.parts());
        Map<String, String> stored = checkedParts(userId, request.parts(), avatar.getParts());
        makeActive(userId, avatar);
        return store(userId, avatar, request, stored);
    }

    /**
     * Macht einen eigenen Avatar zum Profilbild.
     *
     * @param userId angemeldete Person
     * @param id     ID des Avatars
     * @return jetzt aktiver Avatar
     * @throws ResourceNotFoundException wenn es den Avatar nicht gibt oder er jemand anderem gehört
     */
    @Transactional
    public AvatarResponse activate(long userId, long id) {
        avatars.lockForUser(userId);
        Avatar avatar = own(userId, id);
        makeActive(userId, avatar);
        return toResponse(avatar, 0);
    }

    /**
     * Löscht eigene Avatare: alle oder keinen. Der aktive Avatar bleibt immer.
     *
     * @param userId angemeldete Person
     * @param ids    IDs der Avatare, mindestens eine
     * @throws InvalidInputException     wenn keine ID angegeben ist
     * @throws ResourceNotFoundException wenn ein Avatar nicht existiert oder jemand anderem gehört
     * @throws ConflictException         wenn der aktive Avatar dabei ist
     */
    @Transactional
    public void delete(long userId, Collection<Long> ids) {
        Set<Long> wanted = new HashSet<>(ids);
        wanted.remove(null);
        if (wanted.isEmpty()) {
            throw new InvalidInputException(NOTHING_SELECTED);
        }
        avatars.lockForUser(userId);
        List<Avatar> found = avatars.findOwn(userId, wanted);
        if (found.size() != wanted.size()) {
            throw new ResourceNotFoundException(NOT_FOUND);
        }
        if (found.stream().anyMatch(Avatar::isActive)) {
            throw new ConflictException(ACTIVE_NOT_DELETABLE);
        }
        found.forEach(avatars::delete);
        LOG.debugf("Deleted %d avatars of user %d", found.size(), userId);
    }

    private Avatar own(long userId, long id) {
        return avatars.findOwn(userId, id).orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
    }

    /**
     * Macht einen Avatar zum einzigen aktiven. Der bisher aktive verliert die Rolle zuerst und wird sofort
     * geschrieben, weil die Datenbank nie zwei aktive Avatare derselben Person zulässt.
     */
    private void makeActive(long userId, Avatar avatar) {
        avatars.findByUser(userId).filter(current -> !current.getId().equals(avatar.getId())).ifPresent(current -> {
            current.setActive(false);
            avatars.flush();
        });
        avatar.setActive(true);
    }

    private AvatarResponse store(long userId, Avatar avatar, AvatarRequest request) {
        checkComplete(request.parts());
        return store(userId, avatar, request, checkedParts(userId, request.parts(), avatar.getParts()));
    }

    private AvatarResponse store(long userId, Avatar avatar, AvatarRequest request, Map<String, String> stored) {
        avatar.replaceParts(stored, clock.instant());
        avatar.color(request.skinTone(), request.hairColor(), request.eyeColor());
        avatar.adjustFace(AvatarFace.complete(request.face()));
        avatars.persist(avatar);
        int awarded = xp.awardOnce(userId, XpSource.AVATAR_CREATED, XP_REF, config.xp().avatarCreated());
        LOG.debugf("Saved avatar of user %d", userId);
        return toResponse(avatar, awarded);
    }

    private static void checkComplete(Map<CosmeticCategory, String> parts) {
        boolean complete = Arrays.stream(CosmeticCategory.values())
                .filter(CosmeticCategory::required)
                .allMatch(parts::containsKey);
        if (!complete) {
            throw new InvalidInputException(MISSING_PART);
        }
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
                        cosmetic.getUnlockType(), summary(cosmetic.getMilestone(), earned), cosmetic.getNameDe(),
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

    /** Versteckte Meilensteine verrät auch ein gesperrtes Teil nicht. */
    private static MilestoneSummaryResponse summary(Milestone milestone, Set<String> earned) {
        boolean secret = milestone != null && milestone.isHidden() && !earned.contains(milestone.getKey());
        if (milestone == null || secret) {
            return null;
        }
        return new MilestoneSummaryResponse(milestone.getKey(), milestone.getType(), milestone.getTarget(),
                milestone.getNameDe(), milestone.getNameEn(), milestone.getDescriptionDe(),
                milestone.getDescriptionEn());
    }

    private static AvatarResponse toResponse(Avatar avatar, int xpAwarded) {
        Map<CosmeticCategory, String> parts = new EnumMap<>(CosmeticCategory.class);
        avatar.getParts().forEach((category, key) -> parts.put(CosmeticCategory.valueOf(category), key));
        return new AvatarResponse(avatar.getId(), avatar.isActive(), parts, avatar.getSkinTone(),
                avatar.getHairColor(), avatar.getEyeColor(),
                avatar.getFace(), avatar.getUpdatedAt(), xpAwarded);
    }
}
