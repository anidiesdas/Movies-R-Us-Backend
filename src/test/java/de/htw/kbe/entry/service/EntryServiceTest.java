package de.htw.kbe.entry.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.common.InvalidInputException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class EntryServiceTest {

    @Test
    void normalizeTags_withMixedInput_trimsLowercasesAndRemovesDuplicates() {
        List<String> tags = EntryService.normalizeTags(List.of(" Kino ", "KINO", "", "Mit Freunden"));

        assertEquals(List.of("kino", "mit freunden"), tags);
    }

    @Test
    void normalizeTags_withNull_returnsEmptyList() {
        assertTrue(EntryService.normalizeTags(null).isEmpty());
    }

    @Test
    void normalizeTags_withElevenDistinctTags_throws() {
        List<String> tags = IntStream.rangeClosed(1, 11).mapToObj(i -> "tag" + i).toList();

        assertThrows(InvalidInputException.class, () -> EntryService.normalizeTags(tags));
    }

    @Test
    void normalizeTags_withElevenTagsAndDuplicates_keepsTen() {
        List<String> tags = new ArrayList<>(IntStream.rangeClosed(1, 10).mapToObj(i -> "tag" + i).toList());
        tags.add("TAG1");

        assertEquals(10, EntryService.normalizeTags(tags).size());
    }

    @Test
    void normalizeTags_withTooLongTag_throws() {
        List<String> tags = List.of("a".repeat(31));

        assertThrows(InvalidInputException.class, () -> EntryService.normalizeTags(tags));
    }

    @Test
    void isHalfStep_withHalfAndWholeStars_returnsTrue() {
        assertTrue(EntryService.isHalfStep(new BigDecimal("0.5")));
        assertTrue(EntryService.isHalfStep(new BigDecimal("4.0")));
        assertTrue(EntryService.isHalfStep(new BigDecimal("3.50")));
    }

    @Test
    void isHalfStep_withOtherFractions_returnsFalse() {
        assertFalse(EntryService.isHalfStep(new BigDecimal("3.3")));
        assertFalse(EntryService.isHalfStep(new BigDecimal("4.25")));
    }
}
