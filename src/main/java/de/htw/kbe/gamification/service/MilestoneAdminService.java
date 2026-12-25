package de.htw.kbe.gamification.service;

import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.gamification.dto.BadgeCategory;
import de.htw.kbe.gamification.dto.MilestoneAdminResponse;
import de.htw.kbe.gamification.dto.MilestoneCreateRequest;
import de.htw.kbe.gamification.dto.MilestoneOrderRequest;
import de.htw.kbe.gamification.dto.MilestoneType;
import de.htw.kbe.gamification.dto.MilestoneUpdateRequest;
import de.htw.kbe.gamification.entity.Cosmetic;
import de.htw.kbe.gamification.entity.Milestone;
import de.htw.kbe.gamification.repository.BadgeRepository;
import de.htw.kbe.gamification.repository.CosmeticRepository;
import de.htw.kbe.gamification.repository.MilestoneRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Verwaltung der Meilensteine: anlegen, ändern, sortieren und löschen. Nur für die Verwaltung (Rolle
 * {@code admin}).
 *
 * <p>Der Schlüssel bleibt nach dem Anlegen fest, weil erreichte Meilensteine und XP-Gutschriften ihn
 * benutzen. Gelöscht werden kann ein Meilenstein nur, solange ihn niemand erreicht hat und kein Teil an
 * ihm hängt; sonst lässt er sich ausschalten.
 */
@ApplicationScoped
public class MilestoneAdminService {

    private static final Logger LOG = Logger.getLogger(MilestoneAdminService.class);
    private static final String NOT_FOUND = "Diesen Meilenstein gibt es nicht.";
    private static final String TAKEN = "Diesen Schlüssel gibt es schon.";
    private static final String NAMES_MISSING = "Ein Abzeichen braucht einen deutschen und einen englischen Namen.";
    private static final String IN_USE =
            "Dieser Meilenstein ist schon erreicht oder schaltet Teile frei. Schalte ihn stattdessen aus.";
    private static final String SPECIAL_ONLY_FROM_SHEET =
            "Eigene Regeln gibt es nur für Meilensteine aus dem Google Sheet.";
    private static final String RULE_FROM_SHEET =
            "Regel und Zielwert dieses Meilensteins kommen aus dem Google Sheet.";
    private static final String ORDER_INCOMPLETE = "Bitte jeden Meilenstein genau einmal angeben.";

    private final MilestoneRepository milestones;
    private final CosmeticRepository cosmetics;
    private final BadgeRepository badges;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param milestones Meilensteine
     * @param cosmetics  Cosmetics (Belohnungen)
     * @param badges     erreichte Meilensteine
     * @param clock      Uhr
     */
    public MilestoneAdminService(MilestoneRepository milestones, CosmeticRepository cosmetics,
            BadgeRepository badges, Clock clock) {
        this.milestones = milestones;
        this.cosmetics = cosmetics;
        this.badges = badges;
        this.clock = clock;
    }

    /**
     * Alle Meilensteine in der Reihenfolge der Anzeige, auch ausgeschaltete.
     *
     * @return Liste
     */
    @Transactional
    public List<MilestoneAdminResponse> list() {
        return milestones.listSorted().stream().map(this::toResponse).toList();
    }

    /**
     * Legt einen Meilenstein am Ende der Liste an.
     *
     * @param request Daten
     * @return angelegter Meilenstein
     * @throws ConflictException     wenn es den Schlüssel schon gibt
     * @throws InvalidInputException wenn einem Abzeichen ein Name fehlt oder die Regel nur für das Sheet ist
     */
    @Transactional
    public MilestoneAdminResponse create(MilestoneCreateRequest request) {
        if (request.type() == MilestoneType.SPECIAL) {
            throw new InvalidInputException(SPECIAL_ONLY_FROM_SHEET);
        }
        if (milestones.findByKey(request.key()).isPresent()) {
            throw new ConflictException(TAKEN);
        }
        Instant now = clock.instant();
        Milestone milestone = new Milestone(request.key(), milestones.maxSortOrder() + SortOrder.STEP, now);
        apply(milestone, request.type(), request.target(), request.badgeCategory(), request.nameDe(),
                request.nameEn(), request.enabled(), now);
        milestones.persist(milestone);
        LOG.infof("Created milestone %s", milestone.getKey());
        return toResponse(milestone);
    }

    /**
     * Ändert einen Meilenstein; der Schlüssel bleibt.
     *
     * @param key     Schlüssel
     * @param request Daten
     * @return geänderter Meilenstein
     * @throws ResourceNotFoundException wenn es ihn nicht gibt
     * @throws InvalidInputException     wenn einem Abzeichen ein Name fehlt oder die Regel aus dem Sheet kommt
     */
    @Transactional
    public MilestoneAdminResponse update(String key, MilestoneUpdateRequest request) {
        Milestone milestone = find(key);
        boolean ruleChanged = milestone.getType() != request.type() || milestone.getTarget() != request.target();
        if (ruleChanged && milestone.isFromSheet()) {
            throw new InvalidInputException(RULE_FROM_SHEET);
        }
        if (ruleChanged && request.type() == MilestoneType.SPECIAL) {
            throw new InvalidInputException(SPECIAL_ONLY_FROM_SHEET);
        }
        apply(milestone, request.type(), request.target(), request.badgeCategory(), request.nameDe(),
                request.nameEn(), request.enabled(), clock.instant());
        LOG.infof("Updated milestone %s", key);
        return toResponse(milestone);
    }

    /**
     * Löscht einen Meilenstein, den niemand erreicht hat und an dem kein Teil hängt.
     *
     * @param key Schlüssel
     * @throws ResourceNotFoundException wenn es ihn nicht gibt
     * @throws ConflictException         wenn er schon erreicht ist oder Teile freischaltet
     */
    @Transactional
    public void delete(String key) {
        Milestone milestone = find(key);
        if (badges.countByKey(key) > 0 || !cosmetics.findByMilestone(milestone.getId()).isEmpty()) {
            throw new ConflictException(IN_USE);
        }
        milestones.delete(milestone);
        LOG.infof("Deleted milestone %s", key);
    }

    /**
     * Setzt die Reihenfolge aller Meilensteine.
     *
     * @param request alle Schlüssel in der neuen Reihenfolge
     * @return Liste in der neuen Reihenfolge
     * @throws InvalidInputException wenn ein Schlüssel fehlt, doppelt oder unbekannt ist
     */
    @Transactional
    public List<MilestoneAdminResponse> reorder(MilestoneOrderRequest request) {
        Map<String, Milestone> byKey = milestones.listSorted().stream()
                .collect(Collectors.toMap(Milestone::getKey, Function.identity()));
        Instant now = clock.instant();
        SortOrder.apply(request.keys(), byKey, ORDER_INCOMPLETE,
                (milestone, position) -> milestone.moveTo(position, now));
        LOG.info("Reordered milestones");
        return list();
    }

    private Milestone find(String key) {
        return milestones.findByKey(key).orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
    }

    private static void apply(Milestone milestone, MilestoneType type, int target, BadgeCategory category,
            String nameDe, String nameEn, boolean enabled, Instant now) {
        String de = blankToNull(nameDe);
        String en = blankToNull(nameEn);
        if (category != null && (de == null || en == null)) {
            throw new InvalidInputException(NAMES_MISSING);
        }
        milestone.update(type, target, category, de, en, enabled, now);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private MilestoneAdminResponse toResponse(Milestone milestone) {
        List<String> rewards = cosmetics.findByMilestone(milestone.getId()).stream().map(Cosmetic::getKey).toList();
        return new MilestoneAdminResponse(milestone.getKey(), milestone.getType(), milestone.getTarget(),
                milestone.getBadgeCategory(), milestone.getNameDe(), milestone.getNameEn(), milestone.isEnabled(),
                MilestoneRules.available(milestone.getType(), milestone.getKey()), milestone.getSortOrder(),
                badges.countByKey(milestone.getKey()), rewards, milestone.isHidden(),
                milestone.getDescriptionDe(), milestone.getDescriptionEn());
    }
}
