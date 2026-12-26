package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.gamification.entity.Milestone;
import de.htw.kbe.gamification.repository.MilestoneRepository;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Jeder Test läuft in einer Transaktion, die am Ende zurückgerollt wird. */
@QuarkusTest
class MilestoneSheetServiceTest {

    private static final String RULES = """
            Voraussetzung,Schlüssel,Regel,Ziel,Gruppe,Titel (Englisch),Voraussetzung (Englisch)
            1 Film gesehen,FIRST_MOVIE,MOVIES_WATCHED,1,MOVIES,One,1 movie watched
            Neu,SHEET_TEST,MOVIES_WATCHED,7,MOVIES,New,New one
            """;
    private static final String SHEET = """
            Titel,Voraussetzung,Hidden
            Ganz neu,Neu,Ja
            Umbenannt,1 Film gesehen,Nein
            """;
    private static final String FIRST_MOVIE = "FIRST_MOVIE";

    @Inject
    MilestoneSheetService service;

    @Inject
    MilestoneRepository milestones;

    @Inject
    EntityManager entityManager;

    @Test
    @TestTransaction
    void synchronize_changedSheet_takesOverTitleOrderAndHidden() {
        assertTrue(service.synchronize(SHEET, RULES));

        Milestone added = find("SHEET_TEST");
        Milestone renamed = find(FIRST_MOVIE);
        assertTrue(added.isHidden());
        assertTrue(added.isEnabled());
        assertEquals("Umbenannt", renamed.getNameDe());
        assertEquals("1 Film gesehen", renamed.getDescriptionDe());
        assertTrue(added.getSortOrder() < renamed.getSortOrder());
    }

    @Test
    @TestTransaction
    void synchronize_rowMissingInSheet_isSwitchedOffButKept() {
        service.synchronize(SHEET, RULES);

        assertFalse(find("MOVIES_10").isEnabled());
        // Stand schon vor dem Sheet in der Datenbank, hat eine Regel, aber keine Zeile
        assertFalse(find("TEN_GENRES").isEnabled());
        assertTrue(find("LEVEL_11").isEnabled());
    }

    @Test
    @TestTransaction
    void synchronize_sameSheetAgain_keepsChangesFromAdministration() {
        service.synchronize(SHEET, RULES);
        find(FIRST_MOVIE).moveTo(5, Instant.EPOCH);

        assertFalse(service.synchronize(SHEET, RULES));
        assertEquals(5, find(FIRST_MOVIE).getSortOrder());
    }

    @Test
    @TestTransaction
    void synchronize_requirementWithoutRule_changesNothing() {
        String broken = SHEET + "Unbekannt,Gibt es nicht,Nein\n";

        assertThrows(IllegalStateException.class, () -> service.synchronize(broken, RULES));

        entityManager.clear();
        assertEquals("Klappe, die Erste!", find(FIRST_MOVIE).getNameDe());
    }

    @Test
    @TestTransaction
    void synchronize_hiddenEmptiedAndFilledAgain_switchesOffAndOn() {
        service.synchronize(SHEET, RULES);

        service.synchronize(SHEET.replace("gesehen,Nein", "gesehen,"), RULES);
        assertFalse(find(FIRST_MOVIE).isEnabled());

        // Eine leere Zeile dazu, damit sich die Prüfsumme vom ersten Stand unterscheidet
        service.synchronize(SHEET + "\n", RULES);
        assertTrue(find(FIRST_MOVIE).isEnabled());
    }

    private Milestone find(String key) {
        return milestones.findByKey(key).orElseThrow();
    }
}
