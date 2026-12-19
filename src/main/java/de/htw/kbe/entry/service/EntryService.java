package de.htw.kbe.entry.service;

import de.htw.kbe.catalog.dto.CollectionResponse;
import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.ExternalServiceException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.common.dto.PageResponse;
import de.htw.kbe.entry.dto.CollectionWatchedRequest;
import de.htw.kbe.entry.dto.CollectionWatchedResponse;
import de.htw.kbe.entry.dto.EntryCreateRequest;
import de.htw.kbe.entry.dto.EntryResponse;
import de.htw.kbe.entry.dto.EntryRewatchRequest;
import de.htw.kbe.entry.dto.EntryRules;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.EntryUpdateRequest;
import de.htw.kbe.entry.entity.Entry;
import de.htw.kbe.entry.event.EntryChangedEvent;
import de.htw.kbe.entry.event.EntryDeletedEvent;
import de.htw.kbe.entry.repository.EntryRepository;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jboss.logging.Logger;

/**
 * Eigene Filmliste: Filme als gesehen oder auf der Watchlist speichern, ändern und löschen.
 *
 * <p>Jeder Eintrag merkt sich, wann er gespeichert wurde ({@code createdAt}) und bei gesehenen Filmen,
 * wann der Film geschaut wurde ({@code watchedAt}, Datum und Uhrzeit). Fremde Einträge antworten mit
 * {@code 404}, damit niemand erfährt, dass es sie gibt. Jede Änderung feuert ein {@link EntryChangedEvent},
 * jedes Löschen ein {@link EntryDeletedEvent}; darauf reagieren z. B. die Erfahrungspunkte.
 */
@ApplicationScoped
public class EntryService {

    private static final Logger LOG = Logger.getLogger(EntryService.class);
    private static final String NOT_FOUND = "Diesen Eintrag gibt es nicht.";
    private static final String ALREADY_LISTED = "Dieser Film ist bereits in deiner Liste.";
    private static final String CHANGED_ELSEWHERE =
            "Der Eintrag wurde inzwischen auf einem anderen Gerät geändert. Lade ihn neu und versuche es nochmal.";
    private static final String RATING_ONLY_WATCHED = "Bewerten kannst du nur Filme, die du gesehen hast.";
    private static final String WATCHED_AT_ONLY_WATCHED = "Einen Gesehen-Zeitpunkt gibt es nur bei gesehenen Filmen.";
    private static final String WATCHED_AT_IN_FUTURE = "Der Gesehen-Zeitpunkt darf nicht in der Zukunft liegen.";
    private static final String REWATCH_ONLY_WATCHED =
            "Nochmal gesehen geht nur bei Filmen, die du schon als gesehen eingetragen hast.";
    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    private final EntryRepository entries;
    private final CatalogService catalog;
    private final MoviesRusConfig config;
    private final Clock clock;
    private final Event<EntryChangedEvent> changed;
    private final Event<EntryDeletedEvent> deleted;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param entries Einträge
     * @param catalog Katalog (Filme prüfen und anzeigen)
     * @param config  Einstellungen
     * @param clock   Uhr
     * @param changed Event für angelegte und geänderte Einträge
     * @param deleted Event für gelöschte Einträge
     */
    public EntryService(EntryRepository entries, CatalogService catalog, MoviesRusConfig config, Clock clock,
            Event<EntryChangedEvent> changed, Event<EntryDeletedEvent> deleted) {
        this.entries = entries;
        this.catalog = catalog;
        this.config = config;
        this.clock = clock;
        this.changed = changed;
        this.deleted = deleted;
    }

    /**
     * Eigene Einträge, neueste zuerst: gesehene nach Gesehen-Zeitpunkt, die übrigen nach Speicherzeitpunkt.
     *
     * @param userId angemeldete Person
     * @param status nur dieser Status, oder {@code null} für alle
     * @param tmdbId nur der Eintrag zu diesem Film, oder {@code null} für alle
     * @param page   Seite, beginnt bei 0
     * @param size   Größe der Seite, oder {@code null} für den Standardwert
     * @return Seite mit Einträgen
     */
    @Transactional
    public PageResponse<EntryResponse> list(long userId, EntryStatus status, Long tmdbId, int page, Integer size) {
        int pageSize = pageSize(size);
        if (page < 0) {
            throw new InvalidInputException("Die Seite darf nicht negativ sein.");
        }
        if (tmdbId != null) {
            List<EntryResponse> items = entries.findByUserAndMovie(userId, tmdbId)
                    .filter(entry -> status == null || entry.getStatus() == status)
                    .map(this::toResponse).stream().toList();
            return new PageResponse<>(items, 0, pageSize, items.size());
        }
        PanacheQuery<Entry> query = entries.findByUser(userId, status).page(page, pageSize);
        List<EntryResponse> items = query.list().stream().map(this::toResponse).toList();
        return new PageResponse<>(items, page, pageSize, query.count());
    }

    /**
     * Ein eigener Eintrag.
     *
     * @param userId angemeldete Person
     * @param id     ID des Eintrags
     * @return Eintrag
     */
    @Transactional
    public EntryResponse get(long userId, long id) {
        return toResponse(findOwned(userId, id));
    }

    /**
     * Film eintragen. Gibt es den Film schon in der Liste, antwortet der Service mit {@code 409}; das Frontend
     * bietet dann an, den vorhandenen Eintrag zu öffnen.
     *
     * @param userId  angemeldete Person
     * @param request Film, Status und optional Bewertung, Zeitpunkt und Tags
     * @return neuer Eintrag
     */
    @Transactional
    public EntryResponse create(long userId, EntryCreateRequest request) {
        long tmdbId = request.tmdbId();
        if (entries.findByUserAndMovie(userId, tmdbId).isPresent()) {
            throw new ConflictException(ALREADY_LISTED);
        }
        final MovieSummaryResponse movie = catalog.getSummary(tmdbId);
        Entry entry = new Entry(userId, tmdbId);
        apply(entry, request.status(), request.rating(), request.watchedAt(), request.tags());
        entries.persist(entry);
        entries.flush();
        LOG.infof("User %d added movie %d as %s", userId, tmdbId, entry.getStatus());
        fireChanged(entry);
        return toResponseWith(entry, movie);
    }

    /**
     * Eintrag ändern, z. B. von der Watchlist auf gesehen. Es bleibt derselbe Eintrag.
     *
     * @param userId  angemeldete Person
     * @param id      ID des Eintrags
     * @param request neue Werte und die zuletzt gelesene Version
     * @return geänderter Eintrag
     */
    @Transactional
    public EntryResponse update(long userId, long id, EntryUpdateRequest request) {
        Entry entry = findOwned(userId, id);
        if (entry.getVersion() != request.version()) {
            throw new ConflictException(CHANGED_ELSEWHERE);
        }
        apply(entry, request.status(), request.rating(), request.watchedAt(), request.tags());
        flushOrConflict();
        fireChanged(entry);
        return toResponse(entry);
    }

    /**
     * Einen schon gesehenen Film nochmal gesehen: zählt {@code rewatchCount} hoch und setzt den
     * Gesehen-Zeitpunkt auf das letzte Schauen. Es bleibt ein Eintrag, und es gibt keine neuen
     * Erfahrungspunkte für das Eintragen.
     *
     * @param userId  angemeldete Person
     * @param id      ID des Eintrags
     * @param request Zeitpunkt und zuletzt gelesene Version
     * @return geänderter Eintrag
     */
    @Transactional
    public EntryResponse rewatch(long userId, long id, EntryRewatchRequest request) {
        Entry entry = findOwned(userId, id);
        if (entry.getVersion() != request.version()) {
            throw new ConflictException(CHANGED_ELSEWHERE);
        }
        if (entry.getStatus() != EntryStatus.WATCHED) {
            throw new InvalidInputException(REWATCH_ONLY_WATCHED);
        }
        Instant now = clock.instant();
        Instant watchedAt = request.watchedAt() == null ? now : request.watchedAt();
        checkNotInFuture(watchedAt, now);
        entry.markRewatched(watchedAt);
        flushOrConflict();
        LOG.infof("User %d rewatched entry %d", userId, id);
        fireChanged(entry);
        return toResponse(entry);
    }

    /**
     * Alle erschienenen Teile einer Filmreihe als gesehen markieren. Jeder Teil bekommt höchstens einen
     * Eintrag: neue Teile werden angelegt, Teile auf der Watchlist oder „abgebrochen“ wechseln auf gesehen,
     * schon gesehene bleiben unverändert. Teile ohne Datum oder mit Datum in der Zukunft werden übersprungen.
     *
     * @param userId  angemeldete Person
     * @param request Filmreihe und optional der Zeitpunkt
     * @return Zählung und Einträge aller erschienenen Teile
     */
    @Transactional
    public CollectionWatchedResponse markCollectionWatched(long userId, CollectionWatchedRequest request) {
        Instant now = clock.instant();
        if (request.watchedAt() != null) {
            checkNotInFuture(request.watchedAt(), now);
        }
        final CollectionResponse collection = catalog.getCollection(request.collectionId());
        LocalDate today = LocalDate.ofInstant(now, ZoneId.of(config.timeZone()));
        int created = 0;
        int updated = 0;
        int unchanged = 0;
        int skipped = 0;
        List<EntryResponse> result = new ArrayList<>();
        for (MovieSummaryResponse part : collection.parts()) {
            if (part.releaseDate() == null || part.releaseDate().isAfter(today)) {
                skipped++;
                continue;
            }
            Entry entry = entries.findByUserAndMovie(userId, part.tmdbId()).orElse(null);
            if (entry == null) {
                entry = new Entry(userId, part.tmdbId());
                apply(entry, EntryStatus.WATCHED, null, request.watchedAt(), List.of());
                entries.persist(entry);
                created++;
            } else if (entry.getStatus() == EntryStatus.WATCHED) {
                unchanged++;
            } else {
                apply(entry, EntryStatus.WATCHED, null, request.watchedAt(), entry.getTags());
                updated++;
            }
            flushOrConflict();
            fireChanged(entry);
            result.add(toResponseWith(entry, summaryOr(part)));
        }
        LOG.infof("User %d marked collection %d as watched: %d new, %d updated", userId, collection.id(),
                created, updated);
        return new CollectionWatchedResponse(collection.id(), collection.name(), created, updated, unchanged,
                skipped, result);
    }

    /**
     * Eintrag löschen.
     *
     * @param userId angemeldete Person
     * @param id     ID des Eintrags
     */
    @Transactional
    public void delete(long userId, long id) {
        entries.delete(findOwned(userId, id));
        deleted.fire(new EntryDeletedEvent(userId, id));
        LOG.infof("User %d deleted entry %d", userId, id);
    }

    /**
     * Bereitet Tags auf: getrimmt, klein geschrieben, ohne leere und ohne doppelte, Reihenfolge bleibt.
     *
     * @param tags Tags aus der Anfrage, darf {@code null} sein
     * @return aufbereitete Tags
     */
    static List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return List.of();
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : tags) {
            String clean = tag.trim().toLowerCase(Locale.GERMAN);
            if (clean.length() > EntryRules.TAG_LENGTH_MAX) {
                throw new InvalidInputException(EntryRules.TAG_LENGTH_MESSAGE);
            }
            if (!clean.isEmpty()) {
                normalized.add(clean);
            }
        }
        if (normalized.size() > EntryRules.TAGS_MAX) {
            throw new InvalidInputException(EntryRules.TAGS_MESSAGE);
        }
        return List.copyOf(normalized);
    }

    /**
     * Prüft, ob eine Bewertung in halben Sternen angegeben ist.
     *
     * @param rating Bewertung
     * @return {@code true} für 0,5, 1, 1,5 …
     */
    static boolean isHalfStep(BigDecimal rating) {
        return rating.multiply(TWO).stripTrailingZeros().scale() <= 0;
    }

    private void apply(Entry entry, EntryStatus status, BigDecimal rating, Instant watchedAt, List<String> tags) {
        boolean watched = status == EntryStatus.WATCHED;
        if (rating != null && !watched) {
            throw new InvalidInputException(RATING_ONLY_WATCHED);
        }
        if (rating != null && !isHalfStep(rating)) {
            throw new InvalidInputException(EntryRules.RATING_MESSAGE);
        }
        if (watchedAt != null && !watched) {
            throw new InvalidInputException(WATCHED_AT_ONLY_WATCHED);
        }
        Instant now = clock.instant();
        if (watchedAt != null) {
            checkNotInFuture(watchedAt, now);
        }
        entry.setTags(normalizeTags(tags));
        entry.setStatus(status);
        entry.setRating(rating);
        if (!watched) {
            entry.setWatchedAt(null);
        } else if (watchedAt != null) {
            entry.setWatchedAt(watchedAt);
        } else if (entry.getWatchedAt() == null) {
            entry.setWatchedAt(now);
        }
    }

    private void checkNotInFuture(Instant watchedAt, Instant now) {
        if (watchedAt.isAfter(now.plusSeconds(config.entry().clockSkewSeconds()))) {
            throw new InvalidInputException(WATCHED_AT_IN_FUTURE);
        }
    }

    private void flushOrConflict() {
        try {
            entries.flush();
        } catch (OptimisticLockException e) {
            throw new ConflictException(CHANGED_ELSEWHERE, e);
        }
    }

    private void fireChanged(Entry entry) {
        changed.fire(new EntryChangedEvent(entry.getUserId(), entry.getId(), entry.getTmdbId(), entry.getStatus(),
                entry.getRating() != null));
    }

    /**
     * Kurzform aus dem Katalog, damit der Film für Statistiken und Abzeichen im Zwischenspeicher liegt; ist
     * TMDB gerade nicht erreichbar, reicht die Kurzform aus der Filmreihe.
     */
    private MovieSummaryResponse summaryOr(MovieSummaryResponse fallback) {
        MovieSummaryResponse summary = summaryOrNull(fallback.tmdbId());
        return summary == null ? fallback : summary;
    }

    private int pageSize(Integer size) {
        if (size == null) {
            return config.entry().pageSize();
        }
        if (size < 1 || size > config.entry().maxPageSize()) {
            throw new InvalidInputException("Die Seitengröße muss zwischen 1 und "
                    + config.entry().maxPageSize() + " liegen.");
        }
        return size;
    }

    private Entry findOwned(long userId, long id) {
        return entries.findOwned(userId, id).orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
    }

    private EntryResponse toResponse(Entry entry) {
        return toResponseWith(entry, summaryOrNull(entry.getTmdbId()));
    }

    private MovieSummaryResponse summaryOrNull(long tmdbId) {
        try {
            return catalog.getSummary(tmdbId);
        } catch (ExternalServiceException | ResourceNotFoundException e) {
            LOG.debugf("No summary for movie %d: %s", tmdbId, e.getMessage());
            return null;
        }
    }

    private static EntryResponse toResponseWith(Entry entry, MovieSummaryResponse movie) {
        return new EntryResponse(entry.getId(), entry.getTmdbId(), entry.getStatus(), entry.getRating(),
                entry.getWatchedAt(), entry.getRewatchCount(), List.copyOf(entry.getTags()), entry.getVersion(),
                entry.getCreatedAt(), entry.getUpdatedAt(), movie);
    }
}
