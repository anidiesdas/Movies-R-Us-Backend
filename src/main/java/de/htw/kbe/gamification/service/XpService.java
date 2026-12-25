package de.htw.kbe.gamification.service;

import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.event.EntryChangedEvent;
import de.htw.kbe.entry.event.EntryDeletedEvent;
import de.htw.kbe.gamification.dto.ProgressResponse;
import de.htw.kbe.gamification.dto.World;
import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.XpEvent;
import de.htw.kbe.gamification.repository.XpEventRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.util.List;
import org.jboss.logging.Logger;

/**
 * Erfahrungspunkte gutschreiben und abziehen, Level berechnen.
 *
 * <p>Jede Gutschrift ist eine Zeile in {@code xp_events}; dieselbe Quelle mit derselben Referenz zählt nur
 * einmal. Ein gesehener Film bringt Punkte, seine erste Bewertung auch, und jedes erneute Sehen zählt
 * mit seiner eigenen Nummer.
 */
@ApplicationScoped
public class XpService {

    private static final Logger LOG = Logger.getLogger(XpService.class);
    private static final String REF_SEPARATOR = ":";
    private static final List<XpSource> ENTRY_SOURCES = List.of(XpSource.ENTRY_WATCHED, XpSource.ENTRY_RATED);

    private final XpEventRepository events;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param events Gutschriften
     * @param config Einstellungen
     * @param clock  Uhr
     */
    public XpService(XpEventRepository events, MoviesRusConfig config, Clock clock) {
        this.events = events;
        this.config = config;
        this.clock = clock;
    }

    /**
     * Eigener Fortschritt.
     *
     * @param userId angemeldete Person
     * @return XP, Level und Platz auf dem Spielfeld
     */
    @Transactional
    public ProgressResponse progress(long userId) {
        return progressFor(events.totalPoints(userId), config.xp().levelStep(), config.xp().maxLevel());
    }

    /**
     * Aktuelles Level einer Person.
     *
     * @param userId Person
     * @return Level ab 1
     */
    @Transactional
    public int level(long userId) {
        return levelFor(events.totalPoints(userId), config.xp().levelStep(), config.xp().maxLevel());
    }

    /**
     * Schreibt Punkte gut, wenn es für diese Quelle und Referenz noch keine Gutschrift gibt.
     *
     * @param userId Person
     * @param source Quelle
     * @param ref    Referenz innerhalb der Quelle
     * @param points Punkte
     * @return gutgeschriebene Punkte, 0 wenn schon gutgeschrieben
     */
    @Transactional
    public int awardOnce(long userId, XpSource source, String ref, int points) {
        if (events.exists(userId, source, ref)) {
            return 0;
        }
        award(userId, source, ref, points);
        return points;
    }

    /**
     * Schreibt Punkte für einen gesehenen, bewerteten oder erneut gesehenen Film gut. Gesehen und bewertet
     * zählen je Eintrag einmal, erneutes Sehen je Nummer des erneuten Sehens einmal.
     *
     * @param event geänderter Eintrag
     */
    @Transactional
    public void onEntryChanged(@Observes EntryChangedEvent event) {
        String ref = Long.toString(event.entryId());
        if (event.status() == EntryStatus.WATCHED && !events.exists(event.userId(), XpSource.ENTRY_WATCHED, ref)) {
            award(event.userId(), XpSource.ENTRY_WATCHED, ref, config.xp().entryWatched());
        }
        if (event.rated() && !events.exists(event.userId(), XpSource.ENTRY_RATED, ref)) {
            award(event.userId(), XpSource.ENTRY_RATED, ref, config.xp().entryRated());
        }
        String rewatchRef = rewatchRef(event.entryId(), event.rewatchCount());
        if (event.rewatchCount() > 0 && !events.exists(event.userId(), XpSource.ENTRY_REWATCHED, rewatchRef)) {
            award(event.userId(), XpSource.ENTRY_REWATCHED, rewatchRef, config.xp().entryRewatched());
        }
    }

    /**
     * Zieht die Punkte eines gelöschten Eintrags wieder ab. Abzeichen bleiben erhalten.
     *
     * @param event gelöschter Eintrag
     */
    @Transactional
    public void onEntryDeleted(@Observes EntryDeletedEvent event) {
        long removed = events.deleteBySources(event.userId(), ENTRY_SOURCES, Long.toString(event.entryId()))
                + events.deleteByRefPrefix(event.userId(), XpSource.ENTRY_REWATCHED, event.entryId() + REF_SEPARATOR);
        if (removed > 0) {
            LOG.infof("Removed %d xp events of entry %d for user %d", removed, event.entryId(), event.userId());
        }
    }

    /**
     * XP, ab denen ein Level gilt: {@code step × n × (n − 1)}.
     *
     * @param level Level ab 1
     * @param step  Faktor der Formel
     * @return XP
     */
    static long xpForLevel(int level, int step) {
        return (long) step * level * (level - 1);
    }

    /**
     * Level zu einer Punktzahl.
     *
     * @param xp       Erfahrungspunkte insgesamt
     * @param step     Faktor der Formel
     * @param maxLevel höchstes Level
     * @return Level zwischen 1 und {@code maxLevel}
     */
    static int levelFor(long xp, int step, int maxLevel) {
        int level = 1;
        while (level < maxLevel && xpForLevel(level + 1, step) <= xp) {
            level++;
        }
        return level;
    }

    /**
     * Fortschritt zu einer Punktzahl.
     *
     * @param xp       Erfahrungspunkte insgesamt
     * @param step     Faktor der Level-Formel
     * @param maxLevel höchstes Level
     * @return Fortschritt
     */
    static ProgressResponse progressFor(long xp, int step, int maxLevel) {
        int level = levelFor(xp, step, maxLevel);
        Long next = level < maxLevel ? xpForLevel(level + 1, step) : null;
        World world = World.ofLevel(level);
        int fieldInWorld = (level - 1) % World.LEVELS_PER_WORLD + 1;
        return new ProgressResponse(xp, level, maxLevel, xpForLevel(level, step), next, world,
                world.displayName(), world.ordinal() + 1, fieldInWorld);
    }

    private static String rewatchRef(long entryId, int rewatchCount) {
        return entryId + REF_SEPARATOR + rewatchCount;
    }

    private void award(long userId, XpSource source, String ref, int points) {
        events.persist(new XpEvent(userId, source, ref, points, clock.instant()));
        LOG.debugf("User %d got %d xp for %s %s", userId, points, source, ref);
    }
}
