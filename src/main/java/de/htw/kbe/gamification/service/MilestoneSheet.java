package de.htw.kbe.gamification.service;

import de.htw.kbe.gamification.dto.BadgeCategory;
import de.htw.kbe.gamification.dto.ManagementRules;
import de.htw.kbe.gamification.dto.MilestoneType;
import de.htw.kbe.gamification.dto.SheetMilestone;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

/**
 * Liest das Google Sheet der Meilensteine und verbindet jede Zeile mit ihrer Regel.
 *
 * <p>Das Sheet hat die Spalten Titel, Voraussetzung und Hidden; seine Zeilen bestimmen die Reihenfolge. Die
 * Regel findet sich über die Voraussetzung: Titel, Hidden und Reihenfolge lassen sich frei ändern, eine neue
 * oder geänderte Voraussetzung braucht dagegen erst eine passende Regel.
 */
final class MilestoneSheet {

    private static final String REQUIREMENT = "Voraussetzung";
    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader().setSkipHeaderRecord(true).setTrim(true).setIgnoreEmptyLines(true).get();

    private MilestoneSheet() {
    }

    /**
     * Liest beide Dateien.
     *
     * @param sheet Sheet als CSV
     * @param rules Regeln als CSV
     * @return Meilensteine in der Reihenfolge des Sheets
     * @throws IllegalStateException wenn eine Zeile unvollständig oder doppelt ist oder keine Regel hat
     */
    static List<SheetMilestone> read(String sheet, String rules) {
        Map<String, CSVRecord> ruleByRequirement = new HashMap<>();
        for (CSVRecord rule : parse(rules)) {
            if (ruleByRequirement.put(rule.get(REQUIREMENT), rule) != null) {
                throw new IllegalStateException("Duplicate milestone rule: " + rule.get(REQUIREMENT));
            }
        }
        List<SheetMilestone> milestones = new ArrayList<>();
        Set<String> keys = new HashSet<>();
        for (CSVRecord row : parse(sheet)) {
            if (row.stream().allMatch(String::isBlank)) {
                continue;
            }
            SheetMilestone milestone = toMilestone(row, ruleByRequirement.get(row.get(REQUIREMENT)));
            if (!keys.add(milestone.key())) {
                throw new IllegalStateException("Duplicate milestone in sheet: " + milestone.requirementDe());
            }
            milestones.add(milestone);
        }
        return milestones;
    }

    private static SheetMilestone toMilestone(CSVRecord row, CSVRecord rule) {
        String title = row.get("Titel");
        String requirement = row.get(REQUIREMENT);
        if (title.isEmpty() || title.length() > ManagementRules.NAME_MAX) {
            throw new IllegalStateException("Milestone title must have 1 to 60 characters: " + requirement);
        }
        if (rule == null) {
            throw new IllegalStateException("No rule in meilenstein-regeln.csv for: " + requirement);
        }
        return new SheetMilestone(rule.get("Schlüssel"), title, rule.get("Titel (Englisch)"), requirement,
                rule.get("Voraussetzung (Englisch)"), isHidden(row.get("Hidden"), title),
                MilestoneType.valueOf(rule.get("Regel")), Integer.parseInt(rule.get("Ziel")),
                BadgeCategory.valueOf(rule.get("Gruppe")));
    }

    private static boolean isHidden(String value, String title) {
        return switch (value) {
            case "Ja" -> true;
            case "Nein" -> false;
            default -> throw new IllegalStateException("Hidden must be Ja or Nein: " + title);
        };
    }

    private static List<CSVRecord> parse(String csv) {
        try (CSVParser parser = CSVParser.parse(new StringReader(csv), FORMAT)) {
            return parser.getRecords();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
