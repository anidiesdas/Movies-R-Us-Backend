package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.gamification.dto.BadgeCategoryRequest;
import de.htw.kbe.gamification.dto.BadgeCategoryResponse;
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
            Voraussetzung,Schlüssel,Regel,Ziel,Titel (Englisch),Voraussetzung (Englisch)
            1 Film gesehen,FIRST_MOVIE,MOVIES_WATCHED,1,One,1 movie watched
            Neu,SHEET_TEST,MOVIES_WATCHED,7,New,New one
            """;
    private static final String SHEET = """
            Titel,Voraussetzung,Hidden,Kategorie
            Ganz neu,Neu,Ja,Schätze & Rätsel
            Umbenannt,1 Film gesehen,Nein,filmreihen
            """;
    private static final String FIRST_MOVIE = "FIRST_MOVIE";
    private static final String SAGAS = "Sagas";
    private static final String SERIES = "SERIES";
    private static final String ADDED = "SHEET_TEST";

    @Inject
    MilestoneSheetService service;

    @Inject
    MilestoneRepository milestones;

    @Inject
    BadgeCategoryService categories;

    @Inject
    EntityManager entityManager;

    @Test
    @TestTransaction
    void synchronize_changedSheet_takesOverTitleOrderAndHidden() {
        assertTrue(service.synchronize(SHEET, RULES));

        Milestone added = find(ADDED);
        Milestone renamed = find(FIRST_MOVIE);
        assertTrue(added.isHidden());
        assertTrue(added.isEnabled());
        assertEquals("Umbenannt", renamed.getNameDe());
        assertEquals("1 Film gesehen", renamed.getDescriptionDe());
        assertTrue(added.getSortOrder() < renamed.getSortOrder());
    }

    @Test
    @TestTransaction
    void synchronize_categoryFromSheet_isFoundByNameOrCreated() {
        service.synchronize(SHEET, RULES);

        assertEquals(SERIES, find(FIRST_MOVIE).getBadgeCategory());
        assertEquals("SCHATZE_RATSEL", find(ADDED).getBadgeCategory());
        BadgeCategoryResponse added = categories.list().getLast();
        assertEquals("Schätze & Rätsel", added.nameDe());
        assertEquals("Schätze & Rätsel", added.nameEn());
    }

    @Test
    @TestTransaction
    void synchronize_categoryRenamedInAdministration_isStillFound() {
        categories.update(SERIES, new BadgeCategoryRequest(SAGAS, SAGAS));

        service.synchronize(SHEET, RULES);

        assertEquals(SERIES, find(FIRST_MOVIE).getBadgeCategory());
        assertEquals(SAGAS, categories.list().get(4).nameDe());
    }

    @Test
    @TestTransaction
    void synchronize_withoutCategory_keepsItOrUsesOther() {
        service.synchronize(SHEET.replace(",Schätze & Rätsel", ",").replace(",filmreihen", ","), RULES);

        assertEquals("MOVIES", find(FIRST_MOVIE).getBadgeCategory());
        assertEquals("OTHER", find(ADDED).getBadgeCategory());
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
        String broken = SHEET + "Unbekannt,Gibt es nicht,Nein,\n";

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
