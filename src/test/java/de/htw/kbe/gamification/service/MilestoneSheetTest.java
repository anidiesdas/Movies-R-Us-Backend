package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.gamification.dto.MilestoneType;
import de.htw.kbe.gamification.dto.SheetMilestone;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class MilestoneSheetTest {

    private static final String HEADER = "Titel,Voraussetzung,Hidden,Kategorie\n";
    private static final String RULES = """
            Voraussetzung,Schlüssel,Regel,Ziel,Titel (Englisch),Voraussetzung (Englisch)
            1 Film gesehen,ONE,MOVIES_WATCHED,1,One,1 movie watched
            2 Filme gesehen,TWO,MOVIES_WATCHED,2,Two,2 movies watched
            """;
    /** Meilensteine, deren Funktion es in der App noch nicht gibt. */
    private static final Set<String> NOT_AVAILABLE = Set.of("FIRST_MATCH", "TASTE_MATCH_90",
            "QUIZ_PERFECT");

    @Test
    void read_projectFiles_haveRuleForEveryRow() throws IOException {
        List<SheetMilestone> milestones = MilestoneSheet.read(file("meilensteine.csv"), file("meilenstein-regeln.csv"));

        assertEquals("FIRST_MOVIE", milestones.get(0).key());
        assertTrue(milestones.stream().noneMatch(milestone -> milestone.category().isEmpty()));
        assertEquals(NOT_AVAILABLE, milestones.stream()
                .filter(milestone -> milestone.type() == MilestoneType.SPECIAL)
                .map(SheetMilestone::key)
                .filter(key -> !SpecialRules.isKnown(key))
                .collect(Collectors.toSet()));
    }

    @Test
    void read_rowsInSheetOrder_keepTitleAndHidden() {
        List<SheetMilestone> milestones = MilestoneSheet.read(
                HEADER + "Zwei,2 Filme gesehen,Ja,Klassiker\nEins,1 Film gesehen,Nein,\n,,,\n", RULES);

        assertEquals(List.of("TWO", "ONE"), milestones.stream().map(SheetMilestone::key).toList());
        assertEquals("Zwei", milestones.get(0).titleDe());
        assertTrue(milestones.get(0).hidden());
        assertFalse(milestones.get(1).hidden());
        assertEquals("Klassiker", milestones.get(0).category());
        assertEquals("", milestones.get(1).category());
    }

    @Test
    void read_rowWithoutHidden_isLeftOut() {
        List<SheetMilestone> milestones = MilestoneSheet.read(
                HEADER + "Zwei,2 Filme gesehen,,\nEins,1 Film gesehen,Nein,\nIdee,Noch ohne Regel,,\n", RULES);

        assertEquals(List.of("ONE"), milestones.stream().map(SheetMilestone::key).toList());
    }

    @Test
    void read_requirementWithoutRule_failsAndNamesIt() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> MilestoneSheet.read(HEADER + "Drei,3 Filme gesehen,Nein,\n", RULES));

        assertTrue(error.getMessage().contains("3 Filme gesehen"));
    }

    @Test
    void read_duplicateRowOrBadHiddenOrMissingTitle_fails() {
        String row = "Eins,1 Film gesehen,Nein,\n";

        assertThrows(IllegalStateException.class, () -> MilestoneSheet.read(HEADER + row + row, RULES));
        assertThrows(IllegalStateException.class,
                () -> MilestoneSheet.read(HEADER + "Eins,1 Film gesehen,vielleicht,\n", RULES));
        assertThrows(IllegalStateException.class,
                () -> MilestoneSheet.read(HEADER + ",1 Film gesehen,Nein,\n", RULES));
    }

    @Test
    void read_categoryMissingOrTooLong_isEmptyOrFails() {
        String old = "Titel,Voraussetzung,Hidden\nEins,1 Film gesehen,Nein\n";

        assertEquals("", MilestoneSheet.read(old, RULES).get(0).category());
        assertThrows(IllegalStateException.class,
                () -> MilestoneSheet.read(HEADER + "Eins,1 Film gesehen,Nein," + "x".repeat(61) + "\n", RULES));
    }

    private static String file(String name) throws IOException {
        try (InputStream in = MilestoneSheetTest.class.getResourceAsStream("/gamification/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
