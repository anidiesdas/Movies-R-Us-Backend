package de.htw.kbe.gamification.service;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.ExternalServiceException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.ListedMovie;
import de.htw.kbe.entry.event.EntryChangedEvent;
import de.htw.kbe.entry.service.EntryService;
import de.htw.kbe.gamification.dto.BadgeCategoriesResponse;
import de.htw.kbe.gamification.dto.BadgeResponse;
import de.htw.kbe.gamification.dto.MilestoneType;
import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.Badge;
import de.htw.kbe.gamification.entity.Cosmetic;
import de.htw.kbe.gamification.entity.Milestone;
import de.htw.kbe.gamification.repository.AvatarRepository;
import de.htw.kbe.gamification.repository.BadgeRepository;
import de.htw.kbe.gamification.repository.CosmeticRepository;
import de.htw.kbe.gamification.repository.MilestoneImageRepository;
import de.htw.kbe.gamification.repository.MilestoneRepository;
import de.htw.kbe.group.dto.GroupFacts;
import de.htw.kbe.group.service.GroupService;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.spi.ObserverMethod;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Meilensteine und Abzeichen: Fortschritt berechnen, erreichte Meilensteine speichern und dafür
 * Erfahrungspunkte gutschreiben, für versteckte mehr als für sichtbare und für erreichte Level keine.
 *
 * <p>Welche Meilensteine es gibt, legt das Team im Google Sheet fest ({@link MilestoneSheetService}). Geprüft wird bei
 * jedem gesehenen Film und beim Abruf der Abzeichen; so bekommen auch ältere Konten ihre Meilensteine. Ein
 * erreichter Meilenstein bleibt, auch wenn später Einträge gelöscht werden oder das Team ihn ausschaltet;
 * die Punkte bleiben ebenfalls. Meilensteine schalten außerdem Avatar-Teile frei.
 */
@ApplicationScoped
public class BadgeService {

    private static final Logger LOG = Logger.getLogger(BadgeService.class);
    private static final BigDecimal DISLIKED = BigDecimal.valueOf(4);
    /** Nach {@link XpService}, der den Standardwert nutzt. */
    private static final int AFTER_XP = ObserverMethod.DEFAULT_PRIORITY + 1;

    private final BadgeRepository badges;
    private final MilestoneRepository milestones;
    private final MilestoneImageRepository images;
    private final CosmeticRepository cosmetics;
    private final EntryService entries;
    private final CatalogService catalog;
    private final GroupService groups;
    private final AvatarRepository avatars;
    private final BadgeCategoryService categories;
    private final XpService xp;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param badges     erreichte Meilensteine
     * @param milestones Meilensteine aus der Verwaltung
     * @param images     hochgeladene Icons der Meilensteine
     * @param cosmetics  Avatar-Teile (Belohnungen)
     * @param entries    Filmliste
     * @param catalog    Katalog (Jahr, Genres und Filmreihen)
     * @param groups     Gruppen (Größe, Gründung und Mitglieder)
     * @param avatars    gespeicherte Avatare
     * @param categories Kategorien der Abzeichen
     * @param xp         Erfahrungspunkte und Level
     * @param config     Einstellungen
     * @param clock      Uhr
     */
    public BadgeService(BadgeRepository badges, MilestoneRepository milestones, MilestoneImageRepository images,
            CosmeticRepository cosmetics, EntryService entries, CatalogService catalog, GroupService groups,
            AvatarRepository avatars, BadgeCategoryService categories, XpService xp, MoviesRusConfig config,
            Clock clock) {
        this.badges = badges;
        this.milestones = milestones;
        this.images = images;
        this.cosmetics = cosmetics;
        this.entries = entries;
        this.catalog = catalog;
        this.groups = groups;
        this.avatars = avatars;
        this.categories = categories;
        this.xp = xp;
        this.config = config;
        this.clock = clock;
    }

    /**
     * Alle eingeschalteten Abzeichen mit Fortschritt; noch nicht gespeicherte, aber erreichte Meilensteine
     * werden dabei verliehen. Versteckte stehen erst in der Liste, wenn die Person sie erreicht hat.
     *
     * @param userId angemeldete Person
     * @return Abzeichen in der Reihenfolge der Verwaltung, also der des Google Sheets
     */
    @Transactional
    public List<BadgeResponse> list(long userId) {
        List<Milestone> all = milestones.listSorted();
        Status status = awardReached(userId, all, status(userId, false));
        Map<String, Integer> points = xp.milestonePoints(userId);
        Map<String, Badge> earned = badges.findByUser(userId).stream()
                .collect(Collectors.toMap(Badge::getKey, Function.identity()));
        Map<Long, List<String>> rewards = cosmetics.listSorted().stream()
                .filter(Cosmetic::isEnabled)
                .filter(cosmetic -> cosmetic.getMilestone() != null)
                .collect(Collectors.groupingBy(cosmetic -> cosmetic.getMilestone().getId(),
                        Collectors.mapping(Cosmetic::getKey, Collectors.toList())));
        Map<Long, Instant> versions = images.versions();
        return all.stream()
                .filter(Milestone::isBadge)
                .filter(Milestone::isEnabled)
                .filter(milestone -> !milestone.isHidden() || earned.containsKey(milestone.getKey()))
                .map(milestone -> toResponse(milestone, progress(milestone, all, earned.keySet(), status),
                        earned.get(milestone.getKey()), rewards.getOrDefault(milestone.getId(), List.of()),
                        MilestoneAdminService.imageUrl(milestone.getKey(), versions.get(milestone.getId())),
                        earned.containsKey(milestone.getKey())
                                ? points.getOrDefault(milestone.getKey(), 0) : pointsFor(milestone)))
                .toList();
    }

    /**
     * Kategorien der Abzeichen und die Anzahl der versteckten, damit man sieht, wie viele es noch zu entdecken
     * gibt.
     *
     * @return für alle Personen gleich
     */
    @Transactional
    public BadgeCategoriesResponse categories() {
        long hidden = milestones.listSorted().stream()
                .filter(milestone -> milestone.isBadge() && milestone.isEnabled() && milestone.isHidden())
                .count();
        return new BadgeCategoriesResponse(categories.list(), (int) hidden);
    }

    /**
     * Pinnt Abzeichen im Profil an; die Liste ersetzt die bisherige Auswahl.
     *
     * @param userId angemeldete Person
     * @param keys   Schlüssel erreichter Abzeichen in der gewünschten Reihenfolge
     * @return alle Abzeichen wie bei {@link #list(long)}, mit den neuen Plätzen
     */
    @Transactional
    public List<BadgeResponse> pin(long userId, List<String> keys) {
        if (new HashSet<>(keys).size() < keys.size()) {
            throw new InvalidInputException("Du kannst jedes Abzeichen nur einmal anpinnen.");
        }
        List<BadgeResponse> all = list(userId);
        Set<String> earned = all.stream()
                .filter(BadgeResponse::earned)
                .map(BadgeResponse::key)
                .collect(Collectors.toSet());
        if (!earned.containsAll(keys)) {
            throw new InvalidInputException("Du kannst nur Abzeichen anpinnen, die du schon hast.");
        }
        badges.replacePins(userId, keys);
        return all.stream()
                .map(badge -> badge.withPinPosition(keys.contains(badge.key()) ? keys.indexOf(badge.key()) + 1 : null))
                .toList();
    }

    /**
     * Schlüssel der Meilensteine, die eine Person erreicht hat, z. B. um ihre Avatar-Teile freizuschalten.
     *
     * @param userId Person
     * @return Schlüssel
     */
    @Transactional
    public Set<String> earnedKeys(long userId) {
        return badges.findByUser(userId).stream().map(Badge::getKey).collect(Collectors.toSet());
    }

    /**
     * Prüft nach jedem gesehenen Film, ob neue Meilensteine erreicht sind. Läuft in der Transaktion des
     * Eintrags und nach der Gutschrift für den Film, damit das neue Level schon zählt; ist TMDB dabei nicht
     * erreichbar, zählen Filmreihen erst beim nächsten Mal.
     *
     * @param event geänderter Eintrag
     */
    @Transactional
    public void onEntryChanged(@Observes @Priority(AFTER_XP) EntryChangedEvent event) {
        if (event.status() == EntryStatus.WATCHED) {
            awardReached(event.userId(), milestones.listSorted(), status(event.userId(), event.fromWatchlist()));
        }
    }

    /** Stand einer Person: einfache Kennzahlen und die Daten für eigene Regeln. */
    private record Status(MilestoneRules.Stats stats, MilestoneData data) {

        Status withLevel(int level) {
            return new Status(stats.withLevel(level), data);
        }
    }

    private Status status(long userId, boolean fromWatchlist) {
        List<ListedMovie> list = entries.listedMovies(userId);
        List<ListedMovie> watched = list.stream().filter(movie -> movie.status() == EntryStatus.WATCHED).toList();
        List<MovieFacts> facts = catalog.movieFacts(watched.stream().map(ListedMovie::tmdbId).toList());
        List<CollectionFacts> collections = facts.stream()
                .map(MovieFacts::collectionId)
                .filter(Objects::nonNull)
                .distinct()
                .map(this::collectionFacts)
                .flatMap(Optional::stream)
                .toList();
        GroupFacts groupFacts = groups.facts(userId);
        MilestoneData data = new MilestoneData(list,
                facts.stream().collect(Collectors.toMap(MovieFacts::tmdbId, Function.identity())), collections,
                groupFacts, entries.moviesRatedAtMost(groupFacts.otherMemberIds(), DISLIKED),
                avatars.findByUser(userId).isPresent(), fromWatchlist,
                LocalDate.now(clock.withZone(ZoneId.of(config.timeZone()))));
        return new Status(MilestoneRules.stats(watched, facts, collections, xp.level(userId)), data);
    }

    private static MilestoneRules.Progress progress(Milestone milestone, List<Milestone> all, Set<String> earned,
            Status status) {
        if (milestone.getType() != MilestoneType.SPECIAL) {
            return MilestoneRules.progress(milestone.getType(), milestone.getTarget(), status.stats());
        }
        if (SpecialRules.ALL_MILESTONES.equals(milestone.getKey())) {
            List<String> others = all.stream()
                    .filter(other -> other.isFromSheet() && other.isEnabled() && !other.isHidden())
                    .map(Milestone::getKey)
                    .filter(key -> !key.equals(milestone.getKey()))
                    .toList();
            return MilestoneRules.capped((int) others.stream().filter(earned::contains).count(),
                    Math.max(1, others.size()));
        }
        return SpecialRules.progress(milestone.getKey(), milestone.getTarget(), status.data());
    }

    private Optional<CollectionFacts> collectionFacts(long collectionId) {
        try {
            return Optional.of(catalog.collectionFacts(collectionId));
        } catch (ExternalServiceException | ResourceNotFoundException e) {
            LOG.warnf("Collection %d unavailable for milestones: %s", collectionId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Verleiht alle erreichten Meilensteine. Weil ihre Punkte das Level heben können, wird danach noch einmal
     * geprüft, bis nichts Neues dazukommt.
     */
    private Status awardReached(long userId, List<Milestone> all, Status status) {
        Set<String> earned = new HashSet<>(earnedKeys(userId));
        Status current = status;
        while (awardOnce(userId, all, current, earned)) {
            current = current.withLevel(xp.level(userId));
        }
        return current;
    }

    private boolean awardOnce(long userId, List<Milestone> all, Status status, Set<String> earned) {
        Instant now = clock.instant();
        List<String> awarded = new ArrayList<>();
        // „Abspann“ zuletzt, damit gerade erreichte Meilensteine schon zählen
        List<Milestone> ordered = all.stream()
                .sorted(Comparator.comparing(milestone -> SpecialRules.ALL_MILESTONES.equals(milestone.getKey())))
                .toList();
        for (Milestone milestone : ordered) {
            String key = milestone.getKey();
            boolean reached = milestone.isEnabled() && !earned.contains(key)
                    && MilestoneRules.available(milestone.getType(), key)
                    && progress(milestone, all, earned, status).reached();
            if (reached && badges.insertIfMissing(userId, key, now)) {
                earned.add(key);
                awarded.add(key);
                int points = pointsFor(milestone);
                if (points > 0) {
                    xp.awardOnce(userId, XpSource.MILESTONE_REACHED, key, points);
                }
            }
        }
        if (!awarded.isEmpty()) {
            LOG.infof("User %d reached milestones %s", userId, awarded);
        }
        return !awarded.isEmpty();
    }

    /** Punkte für einen Meilenstein: nur für Abzeichen, und für Level keine, weil Level selbst aus XP entstehen. */
    private int pointsFor(Milestone milestone) {
        if (!milestone.isBadge() || milestone.getType() == MilestoneType.LEVEL_REACHED) {
            return 0;
        }
        return milestone.isHidden() ? config.xp().milestoneHidden() : config.xp().milestoneVisible();
    }

    private static BadgeResponse toResponse(Milestone milestone, MilestoneRules.Progress progress,
            Badge badge, List<String> rewards, String imageUrl, int points) {
        boolean earned = badge != null;
        int goal = progress.goal();
        int current = earned ? goal : progress.progress();
        return new BadgeResponse(milestone.getKey(), milestone.getBadgeCategory(), milestone.getType(),
                milestone.getNameDe(), milestone.getNameEn(), earned, earned ? badge.getEarnedAt() : null, current,
                goal, progress.detail(), MilestoneRules.available(milestone.getType(), milestone.getKey()), rewards,
                milestone.isHidden(), milestone.getDescriptionDe(), milestone.getDescriptionEn(), imageUrl,
                earned ? badge.getPinPosition() : null, points);
    }
}
