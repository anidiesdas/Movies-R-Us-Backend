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
import de.htw.kbe.gamification.dto.BadgeKey;
import de.htw.kbe.gamification.dto.BadgeResponse;
import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.Badge;
import de.htw.kbe.gamification.repository.BadgeRepository;
import de.htw.kbe.gamification.repository.CosmeticRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Abzeichen: Fortschritt berechnen, verdiente Abzeichen speichern und dafür XP gutschreiben.
 *
 * <p>Geprüft wird bei jedem gesehenen Film und beim Abruf der Liste; so bekommen auch Konten, die schon
 * vor den Abzeichen Filme eingetragen hatten, ihre Abzeichen. Ein Abzeichen bleibt, auch wenn später
 * Einträge gelöscht werden; die 25 XP dafür bleiben ebenfalls. Jedes Abzeichen schaltet außerdem ein
 * Avatar-Teil frei (Spalte {@code cosmetics.unlock_badge}).
 */
@ApplicationScoped
public class BadgeService {

    private static final Logger LOG = Logger.getLogger(BadgeService.class);

    private final BadgeRepository badges;
    private final CosmeticRepository cosmetics;
    private final EntryService entries;
    private final CatalogService catalog;
    private final XpService xp;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param badges    erhaltene Abzeichen
     * @param cosmetics Avatar-Teile (Belohnung je Abzeichen)
     * @param entries   Filmliste
     * @param catalog   Katalog (Jahr, Genres und Filmreihen)
     * @param xp        Erfahrungspunkte
     * @param config    Einstellungen
     * @param clock     Uhr
     */
    public BadgeService(BadgeRepository badges, CosmeticRepository cosmetics, EntryService entries,
            CatalogService catalog, XpService xp, MoviesRusConfig config, Clock clock) {
        this.badges = badges;
        this.cosmetics = cosmetics;
        this.entries = entries;
        this.catalog = catalog;
        this.xp = xp;
        this.config = config;
        this.clock = clock;
    }

    /**
     * Alle Abzeichen mit Fortschritt; noch nicht gespeicherte, aber erreichte werden dabei verliehen.
     *
     * @param userId angemeldete Person
     * @return Abzeichen in fester Reihenfolge
     */
    @Transactional
    public List<BadgeResponse> list(long userId) {
        Map<BadgeKey, BadgeRules.Progress> progress = evaluate(userId);
        awardReached(userId, progress);
        Map<BadgeKey, Instant> earned = badges.findByUser(userId).stream()
                .collect(Collectors.toMap(Badge::getKey, Badge::getEarnedAt));
        Map<BadgeKey, String> rewards = cosmetics.keysByBadge();
        return Arrays.stream(BadgeKey.values())
                .map(key -> toResponse(key, progress.get(key), earned.get(key), rewards.get(key)))
                .toList();
    }

    /**
     * Abzeichen, die eine Person schon hat, z. B. um ihre Avatar-Teile freizuschalten.
     *
     * @param userId Person
     * @return erhaltene Abzeichen
     */
    @Transactional
    public Set<BadgeKey> earnedKeys(long userId) {
        return badges.findByUser(userId).stream().map(Badge::getKey).collect(Collectors.toSet());
    }

    /**
     * Prüft nach jedem gesehenen Film, ob neue Abzeichen erreicht sind. Läuft in der Transaktion des
     * Eintrags; ist TMDB dabei nicht erreichbar, zählen Filmreihen erst beim nächsten Mal.
     *
     * @param event geänderter Eintrag
     */
    @Transactional
    public void onEntryChanged(@Observes EntryChangedEvent event) {
        if (event.status() == EntryStatus.WATCHED) {
            awardReached(event.userId(), evaluate(event.userId()));
        }
    }

    private Map<BadgeKey, BadgeRules.Progress> evaluate(long userId) {
        List<WatchedMovie> watched = entries.watchedMovies(userId);
        List<MovieFacts> facts = catalog.movieFacts(watched.stream().map(WatchedMovie::tmdbId).toList());
        List<CollectionFacts> collections = facts.stream()
                .map(MovieFacts::collectionId)
                .filter(Objects::nonNull)
                .distinct()
                .map(this::collectionFacts)
                .flatMap(Optional::stream)
                .toList();
        return BadgeRules.evaluate(watched, facts, collections);
    }

    private Optional<CollectionFacts> collectionFacts(long collectionId) {
        try {
            return Optional.of(catalog.collectionFacts(collectionId));
        } catch (ExternalServiceException | ResourceNotFoundException e) {
            LOG.warnf("Collection %d unavailable for badges: %s", collectionId, e.getMessage());
            return Optional.empty();
        }
    }

    private void awardReached(long userId, Map<BadgeKey, BadgeRules.Progress> progress) {
        Instant now = clock.instant();
        List<BadgeKey> awarded = new ArrayList<>();
        for (BadgeKey key : BadgeKey.values()) {
            if (key.available() && progress.get(key).reached() && badges.insertIfMissing(userId, key, now)) {
                xp.awardOnce(userId, XpSource.BADGE_EARNED, key.name(), config.xp().badgeEarned());
                awarded.add(key);
            }
        }
        if (!awarded.isEmpty()) {
            LOG.infof("User %d earned badges %s", userId, awarded);
        }
    }

    private static BadgeResponse toResponse(BadgeKey key, BadgeRules.Progress progress, Instant earnedAt,
            String reward) {
        boolean earned = earnedAt != null;
        int goal = progress.goal();
        int current = earned ? goal : progress.progress();
        return new BadgeResponse(key, key.category(), earned, earnedAt, current, goal, progress.detail(),
                key.available(), reward);
    }
}
