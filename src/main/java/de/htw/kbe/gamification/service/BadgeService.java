package de.htw.kbe.gamification.service;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.ExternalServiceException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.WatchedMovie;
import de.htw.kbe.entry.event.EntryChangedEvent;
import de.htw.kbe.entry.service.EntryService;
import de.htw.kbe.gamification.dto.BadgeResponse;
import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.Badge;
import de.htw.kbe.gamification.entity.Cosmetic;
import de.htw.kbe.gamification.entity.Milestone;
import de.htw.kbe.gamification.repository.BadgeRepository;
import de.htw.kbe.gamification.repository.CosmeticRepository;
import de.htw.kbe.gamification.repository.MilestoneRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Meilensteine und Abzeichen: Fortschritt berechnen, erreichte Meilensteine speichern und für Abzeichen XP
 * gutschreiben.
 *
 * <p>Welche Meilensteine es gibt, pflegt das Team in der Verwaltung ({@code milestones}). Geprüft wird bei
 * jedem gesehenen Film und beim Abruf der Abzeichen; so bekommen auch ältere Konten ihre Meilensteine. Ein
 * erreichter Meilenstein bleibt, auch wenn später Einträge gelöscht werden oder das Team ihn ausschaltet;
 * die 25 XP eines Abzeichens bleiben ebenfalls. Meilensteine schalten außerdem Avatar-Teile frei.
 */
@ApplicationScoped
public class BadgeService {

    private static final Logger LOG = Logger.getLogger(BadgeService.class);

    private final BadgeRepository badges;
    private final MilestoneRepository milestones;
    private final CosmeticRepository cosmetics;
    private final EntryService entries;
    private final CatalogService catalog;
    private final XpService xp;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param badges     erreichte Meilensteine
     * @param milestones Meilensteine aus der Verwaltung
     * @param cosmetics  Avatar-Teile (Belohnungen)
     * @param entries    Filmliste
     * @param catalog    Katalog (Jahr, Genres und Filmreihen)
     * @param xp         Erfahrungspunkte und Level
     * @param config     Einstellungen
     * @param clock      Uhr
     */
    public BadgeService(BadgeRepository badges, MilestoneRepository milestones, CosmeticRepository cosmetics,
            EntryService entries, CatalogService catalog, XpService xp, MoviesRusConfig config, Clock clock) {
        this.badges = badges;
        this.milestones = milestones;
        this.cosmetics = cosmetics;
        this.entries = entries;
        this.catalog = catalog;
        this.xp = xp;
        this.config = config;
        this.clock = clock;
    }

    /**
     * Alle eingeschalteten Abzeichen mit Fortschritt; noch nicht gespeicherte, aber erreichte Meilensteine
     * werden dabei verliehen.
     *
     * @param userId angemeldete Person
     * @return Abzeichen in der Reihenfolge der Verwaltung
     */
    @Transactional
    public List<BadgeResponse> list(long userId) {
        List<Milestone> all = milestones.listSorted();
        MilestoneRules.Stats stats = stats(userId);
        awardReached(userId, all, stats);
        Map<String, Instant> earned = badges.findByUser(userId).stream()
                .collect(Collectors.toMap(Badge::getKey, Badge::getEarnedAt));
        Map<Long, List<String>> rewards = cosmetics.listSorted().stream()
                .filter(Cosmetic::isEnabled)
                .filter(cosmetic -> cosmetic.getMilestone() != null)
                .collect(Collectors.groupingBy(cosmetic -> cosmetic.getMilestone().getId(),
                        Collectors.mapping(Cosmetic::getKey, Collectors.toList())));
        return all.stream()
                .filter(Milestone::isBadge)
                .filter(Milestone::isEnabled)
                .map(milestone -> toResponse(milestone, MilestoneRules.progress(milestone.getType(),
                        milestone.getTarget(), stats), earned.get(milestone.getKey()),
                        rewards.getOrDefault(milestone.getId(), List.of())))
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
     * Eintrags; ist TMDB dabei nicht erreichbar, zählen Filmreihen erst beim nächsten Mal.
     *
     * @param event geänderter Eintrag
     */
    @Transactional
    public void onEntryChanged(@Observes EntryChangedEvent event) {
        if (event.status() == EntryStatus.WATCHED) {
            awardReached(event.userId(), milestones.listSorted(), stats(event.userId()));
        }
    }

    private MilestoneRules.Stats stats(long userId) {
        List<WatchedMovie> watched = entries.watchedMovies(userId);
        List<MovieFacts> facts = catalog.movieFacts(watched.stream().map(WatchedMovie::tmdbId).toList());
        List<CollectionFacts> collections = facts.stream()
                .map(MovieFacts::collectionId)
                .filter(Objects::nonNull)
                .distinct()
                .map(this::collectionFacts)
                .flatMap(Optional::stream)
                .toList();
        return MilestoneRules.stats(watched, facts, collections, xp.level(userId));
    }

    private Optional<CollectionFacts> collectionFacts(long collectionId) {
        try {
            return Optional.of(catalog.collectionFacts(collectionId));
        } catch (ExternalServiceException | ResourceNotFoundException e) {
            LOG.warnf("Collection %d unavailable for milestones: %s", collectionId, e.getMessage());
            return Optional.empty();
        }
    }

    private void awardReached(long userId, List<Milestone> all, MilestoneRules.Stats stats) {
        Instant now = clock.instant();
        List<String> awarded = new ArrayList<>();
        for (Milestone milestone : all) {
            boolean reached = milestone.isEnabled() && milestone.getType().available()
                    && MilestoneRules.progress(milestone.getType(), milestone.getTarget(), stats).reached();
            if (reached && badges.insertIfMissing(userId, milestone.getKey(), now)) {
                if (milestone.isBadge()) {
                    xp.awardOnce(userId, XpSource.BADGE_EARNED, milestone.getKey(), config.xp().badgeEarned());
                }
                awarded.add(milestone.getKey());
            }
        }
        if (!awarded.isEmpty()) {
            LOG.infof("User %d reached milestones %s", userId, awarded);
        }
    }

    private static BadgeResponse toResponse(Milestone milestone, MilestoneRules.Progress progress,
            Instant earnedAt, List<String> rewards) {
        boolean earned = earnedAt != null;
        int goal = progress.goal();
        int current = earned ? goal : progress.progress();
        return new BadgeResponse(milestone.getKey(), milestone.getBadgeCategory(), milestone.getType(),
                milestone.getNameDe(), milestone.getNameEn(), earned, earnedAt, current, goal, progress.detail(),
                milestone.getType().available(), rewards);
    }
}
