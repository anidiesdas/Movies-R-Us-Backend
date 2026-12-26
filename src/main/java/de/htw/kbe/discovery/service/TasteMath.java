package de.htw.kbe.discovery.service;

import de.htw.kbe.catalog.dto.MovieFeatures;
import de.htw.kbe.discovery.dto.TasteCategory;
import de.htw.kbe.discovery.dto.TasteItem;
import de.htw.kbe.discovery.dto.TasteWeight;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rechnet Signale in Gewichte des Geschmacksprofils um. Ohne Datenbank, damit sich jede Regel einzeln testen
 * lässt.
 *
 * <p>Jedes Signal hat einen Beitrag (z. B. eine Bewertung von 5 Sternen {@code +1,0}) und ein Datum. Der Beitrag
 * zählt für jedes Merkmal des Films (Genres, Jahrzehnt, Stichwörter, Regie, Hauptrollen) und verliert mit der
 * Halbwertszeit an Gewicht.
 */
final class TasteMath {

    /** Bewertung, die weder „mag“ noch „mag nicht“ bedeutet. */
    static final double NEUTRAL_RATING = 3.0;

    /** Teiler, damit 5 Sterne {@code +1} und 1 Stern {@code −1} ergeben. */
    static final double RATING_DIVISOR = 2.0;

    private static final int DECADE = 10;
    private static final double MIN_WEIGHT = 0.005;
    private static final int SCALE = 2;

    private TasteMath() {
    }

    /**
     * Ein Signal aus der Filmliste.
     *
     * @param value Beitrag, positiv heißt „mag“
     * @param date  Tag des Signals
     * @param movie Merkmale des Films
     */
    record Signal(double value, LocalDate date, MovieFeatures movie) {
    }

    /**
     * Beitrag einer Bewertung: {@code (Sterne − 3) / 2}.
     *
     * @param rating Sterne von 0,5 bis 5
     * @return Beitrag von −1,25 bis 1
     */
    static double ratingValue(BigDecimal rating) {
        return (rating.doubleValue() - NEUTRAL_RATING) / RATING_DIVISOR;
    }

    /**
     * Faktor für das Alter eines Signals: {@code 0,5 ^ (Tage / Halbwertszeit)}. Signale aus der Zukunft zählen
     * voll.
     *
     * @param date         Tag des Signals
     * @param today        heute
     * @param halfLifeDays Halbwertszeit in Tagen
     * @return Faktor zwischen 0 und 1
     */
    static double decay(LocalDate date, LocalDate today, int halfLifeDays) {
        long days = Math.max(0, ChronoUnit.DAYS.between(date, today));
        return Math.pow(0.5, (double) days / halfLifeDays);
    }

    /**
     * Gewichte aus allen Signalen.
     *
     * @param signals      Signale
     * @param today        heute
     * @param halfLifeDays Halbwertszeit in Tagen
     * @return Gewicht je Art und Schlüssel
     */
    static Map<TasteCategory, Map<String, TasteWeight>> weights(Collection<Signal> signals, LocalDate today,
            int halfLifeDays) {
        Map<TasteCategory, Map<String, TasteWeight>> result = new EnumMap<>(TasteCategory.class);
        for (TasteCategory category : TasteCategory.values()) {
            result.put(category, new HashMap<>());
        }
        for (Signal signal : signals) {
            double amount = signal.value() * decay(signal.date(), today, halfLifeDays);
            MovieFeatures movie = signal.movie();
            movie.genres().forEach(genre -> add(result.get(TasteCategory.GENRE), genre, amount));
            if (movie.year() != null) {
                String decade = Integer.toString(movie.year() / DECADE * DECADE);
                add(result.get(TasteCategory.DECADE), decade, decade, amount);
            }
            movie.keywords().forEach(keyword -> add(result.get(TasteCategory.KEYWORD), keyword, amount));
            movie.directors().forEach(director -> add(result.get(TasteCategory.DIRECTOR), director, amount));
            movie.cast().forEach(actor -> add(result.get(TasteCategory.ACTOR), actor, amount));
        }
        result.values().forEach(values -> values.values().removeIf(weight -> Math.abs(weight.weight()) < MIN_WEIGHT));
        return result;
    }

    /**
     * Die stärksten Merkmale einer Art zum Anzeigen: höchstens {@code limit} mit dem größten Betrag, sortiert vom
     * stärksten „mag“ bis zum stärksten „mag nicht“.
     *
     * @param weights Gewichte einer Art
     * @param limit   höchstens so viele
     * @return Merkmale mit Gewicht auf zwei Stellen und Anteil am stärksten Merkmal
     */
    static List<TasteItem> top(Map<String, TasteWeight> weights, int limit) {
        double strongest = weights.values().stream().mapToDouble(weight -> Math.abs(weight.weight())).max().orElse(0);
        if (strongest == 0) {
            return List.of();
        }
        return weights.entrySet().stream()
                .sorted(Comparator.comparingDouble(
                        (Map.Entry<String, TasteWeight> entry) -> -Math.abs(entry.getValue().weight()))
                        .thenComparing(Map.Entry::getKey))
                .limit(limit)
                .sorted(Comparator.comparingDouble(
                        (Map.Entry<String, TasteWeight> entry) -> -entry.getValue().weight())
                        .thenComparing(Map.Entry::getKey))
                .map(entry -> new TasteItem(entry.getKey(), entry.getValue().name(),
                        round(entry.getValue().weight()), round(entry.getValue().weight() / strongest)))
                .toList();
    }

    private static void add(Map<String, TasteWeight> weights, MovieFeatures.Feature feature, double amount) {
        add(weights, Long.toString(feature.id()), feature.name(), amount);
    }

    private static void add(Map<String, TasteWeight> weights, String key, String name, double amount) {
        weights.merge(key, new TasteWeight(name, amount),
                (old, added) -> new TasteWeight(added.name(), old.weight() + added.weight()));
    }

    private static double round(double value) {
        return BigDecimal.valueOf(value).setScale(SCALE, RoundingMode.HALF_UP).doubleValue();
    }
}
