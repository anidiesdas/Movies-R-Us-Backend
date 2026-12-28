package de.htw.kbe.gamification.service;

import de.htw.kbe.gamification.dto.SheetMilestone;
import de.htw.kbe.gamification.entity.Milestone;
import de.htw.kbe.gamification.entity.MilestoneSheetImport;
import de.htw.kbe.gamification.repository.MilestoneRepository;
import de.htw.kbe.gamification.repository.MilestoneSheetImportRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jboss.logging.Logger;

/**
 * Überträgt die Meilensteine aus dem Google Sheet des Teams in die Datenbank.
 *
 * <p>Der letzte Stand des Sheets liegt als {@code gamification/meilensteine.csv} im Projekt, die Regeln dazu in
 * {@code gamification/meilenstein-regeln.csv}. Beim Start wird nur übertragen, wenn sich eine der Dateien geändert
 * hat; Änderungen aus der Verwaltung bleiben also bis zum nächsten neuen Stand. Zeilen, die im Sheet fehlen,
 * werden ausgeschaltet und nicht gelöscht, damit erreichte Meilensteine bleiben.
 */
@ApplicationScoped
public class MilestoneSheetService {

    private static final Logger LOG = Logger.getLogger(MilestoneSheetService.class);
    private static final String SHEET = "/gamification/meilensteine.csv";
    private static final String RULES = "/gamification/meilenstein-regeln.csv";

    private final MilestoneRepository milestones;
    private final MilestoneSheetImportRepository imports;
    private final BadgeCategoryService categories;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param milestones Meilensteine
     * @param imports    bisherige Übertragungen
     * @param categories Kategorien der Abzeichen
     * @param clock      Uhr
     */
    public MilestoneSheetService(MilestoneRepository milestones, MilestoneSheetImportRepository imports,
            BadgeCategoryService categories, Clock clock) {
        this.milestones = milestones;
        this.imports = imports;
        this.categories = categories;
        this.clock = clock;
    }

    /**
     * Überträgt das Sheet beim Start der Anwendung. Hat es Fehler, startet sie mit dem letzten Stand; die
     * Tests melden solche Fehler schon vorher.
     *
     * @param event Start
     */
    @Transactional
    public void onStart(@Observes StartupEvent event) {
        try {
            synchronize(read(SHEET), read(RULES));
        } catch (IllegalStateException e) {
            LOG.error("Milestone sheet was not synchronized", e);
        }
    }

    /**
     * Überträgt einen Stand des Sheets, wenn er sich vom letzten unterscheidet.
     *
     * @param sheet Sheet als CSV
     * @param rules Regeln als CSV
     * @return {@code true}, wenn etwas übertragen wurde
     * @throws IllegalStateException wenn das Sheet Fehler hat; dann ändert sich nichts
     */
    @Transactional
    public boolean synchronize(String sheet, String rules) {
        String checksum = checksum(sheet + rules);
        if (imports.lastChecksum().filter(checksum::equals).isPresent()) {
            return false;
        }
        List<SheetMilestone> rows = MilestoneSheet.read(sheet, rules);
        Set<String> ruleKeys = MilestoneSheet.ruleKeys(rules);
        Instant now = clock.instant();
        Set<String> keys = new HashSet<>();
        int position = 0;
        for (SheetMilestone row : rows) {
            position += SortOrder.STEP;
            keys.add(row.key());
            Optional<Milestone> existing = milestones.findByKey(row.key());
            Milestone milestone = existing.orElse(new Milestone(row.key(), position, now));
            milestone.applySheet(row, categories.keyForSheet(row.category(), milestone.getBadgeCategory()), now);
            milestone.moveTo(position, now);
            if (existing.isEmpty()) {
                milestones.persist(milestone);
            }
        }
        for (Milestone other : milestones.listSorted()) {
            if (!keys.contains(other.getKey())) {
                position += SortOrder.STEP;
                other.moveTo(position, now);
                if (other.isFromSheet() || ruleKeys.contains(other.getKey())) {
                    other.leaveSheet(now);
                }
            }
        }
        imports.persist(new MilestoneSheetImport(checksum, now));
        LOG.infof("Synchronized %d milestones from the sheet", rows.size());
        return true;
    }

    private static String checksum(String content) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private static String read(String file) {
        try (InputStream in = MilestoneSheetService.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("Missing file " + file);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
