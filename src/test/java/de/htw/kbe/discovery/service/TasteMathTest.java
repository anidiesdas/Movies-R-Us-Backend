package de.htw.kbe.discovery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.catalog.dto.MovieFeatures;
import de.htw.kbe.discovery.dto.TasteCategory;
import de.htw.kbe.discovery.dto.TasteItem;
import de.htw.kbe.discovery.dto.TasteWeight;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TasteMathTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);
    private static final int HALF_LIFE = 180;
    private static final double DELTA = 1e-9;
    private static final double NEUTRAL = 5;
    private static final double DIVISOR = 5;
    private static final String SCI_FI = "878";
    private static final String HORROR = "27";
    private static final String EIGHTIES = "1980";

    private static final MovieFeatures SPACE = new MovieFeatures(1L, 2014,
            List.of(feature(878, "Science Fiction"), feature(18, "Drama")),
            List.of(feature(9882, "space")),
            List.of(feature(525, "Christopher Nolan")),
            List.of(feature(10297, "Matthew McConaughey")));

    private static final MovieFeatures SCARY = new MovieFeatures(2L, 1980,
            List.of(feature(27, "Horror"), feature(18, "Drama")),
            List.of(),
            List.of(feature(240, "Stanley Kubrick")),
            List.of(feature(514, "Jack Nicholson")));

    @Test
    void ratingValue_fromZeroToTenPoints_followsPointsMinusFiveByFive() {
        assertEquals(1.0, rating("10"), DELTA);
        assertEquals(0.5, rating("7.5"), DELTA);
        assertEquals(0.0, rating("5"), DELTA);
        assertEquals(-0.1, rating("4.5"), DELTA);
        assertEquals(-1.0, rating("0"), DELTA);
    }

    @Test
    void weights_decadeIsFirstYearOfDecade_andMovieWithoutYearHasNone() {
        MovieFeatures late = new MovieFeatures(3L, 1989, List.of(), List.of(), List.of(), List.of());
        MovieFeatures undated = new MovieFeatures(4L, null, List.of(), List.of(), List.of(), List.of());

        Map<TasteCategory, Map<String, TasteWeight>> weights = TasteMath.weights(List.of(
                new TasteMath.Signal(1.0, TODAY, late),
                new TasteMath.Signal(1.0, TODAY, undated)), TODAY, HALF_LIFE);

        assertEquals(Map.of(EIGHTIES, new TasteWeight(EIGHTIES, 1.0)), weights.get(TasteCategory.DECADE));
    }

    @Test
    void weights_tinyLeftovers_areDropped() {
        Map<TasteCategory, Map<String, TasteWeight>> weights = TasteMath.weights(List.of(
                new TasteMath.Signal(0.004, TODAY, SPACE)), TODAY, HALF_LIFE);

        assertTrue(weights.get(TasteCategory.GENRE).isEmpty());
    }

    @Test
    void decay_halvesAfterHalfLife_andFutureCountsFully() {
        assertEquals(1.0, TasteMath.decay(TODAY, TODAY, HALF_LIFE), DELTA);
        assertEquals(0.5, TasteMath.decay(TODAY.minusDays(HALF_LIFE), TODAY, HALF_LIFE), DELTA);
        assertEquals(0.25, TasteMath.decay(TODAY.minusDays(2L * HALF_LIFE), TODAY, HALF_LIFE), DELTA);
        assertEquals(1.0, TasteMath.decay(TODAY.plusDays(3), TODAY, HALF_LIFE), DELTA);
    }

    @Test
    void weights_addUpPerFeature_andCancelOut() {
        Map<TasteCategory, Map<String, TasteWeight>> weights = TasteMath.weights(List.of(
                new TasteMath.Signal(1.0, TODAY, SPACE),
                new TasteMath.Signal(-1.0, TODAY, SCARY)), TODAY, HALF_LIFE);

        assertEquals(1.0, weights.get(TasteCategory.GENRE).get(SCI_FI).weight(), DELTA);
        assertEquals(-1.0, weights.get(TasteCategory.GENRE).get(HORROR).weight(), DELTA);
        assertNull(weights.get(TasteCategory.GENRE).get("18"), "Drama hebt sich auf");
        assertEquals(1.0, weights.get(TasteCategory.DECADE).get("2010").weight(), DELTA);
        assertEquals(-1.0, weights.get(TasteCategory.DECADE).get(EIGHTIES).weight(), DELTA);
        assertEquals("Christopher Nolan", weights.get(TasteCategory.DIRECTOR).get("525").name());
        assertEquals(-1.0, weights.get(TasteCategory.ACTOR).get("514").weight(), DELTA);
        assertEquals(1.0, weights.get(TasteCategory.KEYWORD).get("9882").weight(), DELTA);
    }

    @Test
    void weights_signalHalfLifeAgo_countsHalf() {
        Map<TasteCategory, Map<String, TasteWeight>> weights = TasteMath.weights(List.of(
                new TasteMath.Signal(1.0, TODAY.minusDays(HALF_LIFE), SPACE)), TODAY, HALF_LIFE);

        assertEquals(0.5, weights.get(TasteCategory.GENRE).get(SCI_FI).weight(), DELTA);
    }

    @Test
    void top_sortsFromLikeToDislike_withAffinityAndLimit() {
        Map<String, TasteWeight> genres = Map.of(
                SCI_FI, new TasteWeight("Science Fiction", 2.0),
                "12", new TasteWeight("Abenteuer", 0.5),
                HORROR, new TasteWeight("Horror", -1.0),
                "35", new TasteWeight("Komödie", 0.1));

        List<TasteItem> top = TasteMath.top(genres, 3);

        assertEquals(List.of(SCI_FI, "12", HORROR), top.stream().map(TasteItem::key).toList());
        assertEquals(1.0, top.get(0).affinity(), DELTA);
        assertEquals(0.25, top.get(1).affinity(), DELTA);
        assertEquals(-0.5, top.get(2).affinity(), DELTA);
        assertEquals(-1.0, top.get(2).weight(), DELTA);
    }

    @Test
    void top_withoutWeights_isEmpty() {
        assertTrue(TasteMath.top(Map.of(), 5).isEmpty());
    }

    private static double rating(String points) {
        return TasteMath.ratingValue(new BigDecimal(points), NEUTRAL, DIVISOR);
    }

    private static MovieFeatures.Feature feature(long id, String name) {
        return new MovieFeatures.Feature(id, name);
    }
}
