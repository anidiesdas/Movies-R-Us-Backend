package de.htw.kbe.gamification.service;

import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.gamification.dto.BadgeCategoryAdminResponse;
import de.htw.kbe.gamification.dto.BadgeCategoryOrderRequest;
import de.htw.kbe.gamification.dto.BadgeCategoryRequest;
import de.htw.kbe.gamification.dto.BadgeCategoryResponse;
import de.htw.kbe.gamification.entity.BadgeCategory;
import de.htw.kbe.gamification.repository.BadgeCategoryRepository;
import de.htw.kbe.gamification.repository.MilestoneRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Kategorien der Abzeichen: anlegen, umbenennen, sortieren und löschen.
 *
 * <p>Das Google Sheet nennt Kategorien bei ihrem deutschen Namen und legt unbekannte neu an. „Versteckt“ gibt es
 * nicht als Kategorie, weil versteckte Abzeichen im Frontend von selbst eine eigene Sammlung bilden.
 */
@ApplicationScoped
public class BadgeCategoryService {

    private static final Logger LOG = Logger.getLogger(BadgeCategoryService.class);
    private static final String HIDDEN_NAME = "Versteckt";
    private static final String HIDDEN_KEY = "HIDDEN";
    private static final String FALLBACK_KEY = "CATEGORY";
    /** Platz für eine angehängte Zahl; Schlüssel dürfen höchstens 40 Zeichen haben. */
    private static final int KEY_BASE_MAX = 34;

    private final BadgeCategoryRepository categories;
    private final MilestoneRepository milestones;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param categories Kategorien
     * @param milestones Meilensteine
     * @param clock      Uhr
     */
    public BadgeCategoryService(BadgeCategoryRepository categories, MilestoneRepository milestones, Clock clock) {
        this.categories = categories;
        this.milestones = milestones;
        this.clock = clock;
    }

    /**
     * Alle Kategorien für die Anzeige.
     *
     * @return Liste in der Reihenfolge der Anzeige
     */
    @Transactional
    public List<BadgeCategoryResponse> list() {
        return categories.listSorted().stream()
                .map(category -> new BadgeCategoryResponse(category.getKey(), category.getNameDe(),
                        category.getNameEn()))
                .toList();
    }

    /**
     * Alle Kategorien für die Verwaltung.
     *
     * @return Liste mit der Anzahl der Meilensteine
     */
    @Transactional
    public List<BadgeCategoryAdminResponse> listForAdmin() {
        return categories.listSorted().stream().map(this::toResponse).toList();
    }

    /**
     * Legt eine Kategorie am Ende der Liste an.
     *
     * @param request Namen
     * @return angelegte Kategorie
     * @throws ConflictException     wenn es den deutschen Namen schon gibt
     * @throws InvalidInputException wenn sie „Versteckt“ heißen soll
     */
    @Transactional
    public BadgeCategoryAdminResponse create(BadgeCategoryRequest request) {
        String nameDe = request.nameDe().strip();
        checkName(nameDe, null);
        return toResponse(add(nameDe, request.nameEn().strip()));
    }

    /**
     * Benennt eine Kategorie um; der Schlüssel bleibt.
     *
     * @param key     Schlüssel
     * @param request Namen
     * @return geänderte Kategorie
     * @throws ResourceNotFoundException wenn es sie nicht gibt
     * @throws ConflictException         wenn eine andere schon so heißt
     * @throws InvalidInputException     wenn sie „Versteckt“ heißen soll
     */
    @Transactional
    public BadgeCategoryAdminResponse update(String key, BadgeCategoryRequest request) {
        BadgeCategory category = find(key);
        String nameDe = request.nameDe().strip();
        checkName(nameDe, key);
        category.rename(nameDe, request.nameEn().strip(), clock.instant());
        LOG.infof("Renamed badge category %s", key);
        return toResponse(category);
    }

    /**
     * Löscht eine leere Kategorie.
     *
     * @param key Schlüssel
     * @throws ResourceNotFoundException wenn es sie nicht gibt
     * @throws ConflictException         wenn noch Meilensteine darin sind
     */
    @Transactional
    public void delete(String key) {
        BadgeCategory category = find(key);
        if (milestones.countByCategory(key) > 0) {
            throw new ConflictException("In dieser Kategorie sind noch Meilensteine. Verschiebe sie zuerst.");
        }
        categories.delete(category);
        LOG.infof("Deleted badge category %s", key);
    }

    /**
     * Setzt die Reihenfolge aller Kategorien.
     *
     * @param request alle Schlüssel in der neuen Reihenfolge
     * @return Liste in der neuen Reihenfolge
     * @throws InvalidInputException wenn ein Schlüssel fehlt, doppelt oder unbekannt ist
     */
    @Transactional
    public List<BadgeCategoryAdminResponse> reorder(BadgeCategoryOrderRequest request) {
        Map<String, BadgeCategory> byKey = categories.listSorted().stream()
                .collect(Collectors.toMap(BadgeCategory::getKey, Function.identity()));
        Instant now = clock.instant();
        SortOrder.apply(request.keys(), byKey, "Bitte jede Kategorie genau einmal angeben.",
                (category, position) -> category.moveTo(position, now));
        LOG.info("Reordered badge categories");
        return listForAdmin();
    }

    /**
     * Prüft, ob es eine Kategorie gibt.
     *
     * @param key Schlüssel
     * @return {@code true}, wenn es sie gibt
     */
    boolean exists(String key) {
        return categories.findByKey(key).isPresent();
    }

    /**
     * Kategorie zu einem Namen aus dem Google Sheet; eine unbekannte wird angelegt und heißt dann vorerst in
     * beiden Sprachen gleich.
     *
     * @param nameDe  Name aus dem Sheet, kann leer sein
     * @param current bisherige Kategorie des Meilensteins oder {@code null}
     * @return Schlüssel; ohne Namen die bisherige Kategorie, sonst „Sonstiges“
     */
    @Transactional
    String keyForSheet(String nameDe, String current) {
        if (nameDe.isEmpty() || HIDDEN_NAME.equalsIgnoreCase(nameDe)) {
            return current == null ? findOrAdd("Sonstiges", "Other") : current;
        }
        return findOrAdd(nameDe, nameDe);
    }

    private String findOrAdd(String nameDe, String nameEn) {
        return categories.findByNameDe(nameDe)
                .or(() -> categories.findBySheetName(nameDe))
                .orElseGet(() -> add(nameDe, nameEn))
                .getKey();
    }

    private BadgeCategory add(String nameDe, String nameEn) {
        List<BadgeCategory> all = categories.listSorted();
        int last = all.isEmpty() ? 0 : all.getLast().getSortOrder();
        BadgeCategory category = new BadgeCategory(freeKey(nameEn), nameDe, nameEn, last + SortOrder.STEP,
                clock.instant());
        categories.persist(category);
        LOG.infof("Created badge category %s", category.getKey());
        return category;
    }

    /** Schlüssel aus dem Namen, z. B. „Movie series“ → {@code MOVIE_SERIES}, bei Bedarf mit Zahl dahinter. */
    private String freeKey(String name) {
        String ascii = Normalizer.normalize(name.replace("ß", "ss"), Normalizer.Form.NFD)
                .toUpperCase(Locale.ROOT)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^[^A-Z]+|_+$", "");
        String base = ascii.length() < 2 ? FALLBACK_KEY : ascii.substring(0, Math.min(KEY_BASE_MAX, ascii.length()));
        String key = base;
        for (int number = 2; HIDDEN_KEY.equals(key) || exists(key); number++) {
            key = base + "_" + number;
        }
        return key;
    }

    private void checkName(String nameDe, String ownKey) {
        if (HIDDEN_NAME.equalsIgnoreCase(nameDe)) {
            throw new InvalidInputException("Versteckte Abzeichen bilden von selbst eine eigene Kategorie.");
        }
        boolean taken = categories.findByNameDe(nameDe)
                .filter(category -> !category.getKey().equals(ownKey))
                .isPresent();
        if (taken) {
            throw new ConflictException("Diese Kategorie gibt es schon.");
        }
    }

    private BadgeCategory find(String key) {
        return categories.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Diese Kategorie gibt es nicht."));
    }

    private BadgeCategoryAdminResponse toResponse(BadgeCategory category) {
        return new BadgeCategoryAdminResponse(category.getKey(), category.getNameDe(), category.getNameEn(),
                category.getSortOrder(), milestones.countByCategory(category.getKey()));
    }
}
