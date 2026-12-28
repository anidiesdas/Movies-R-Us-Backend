package de.htw.kbe.support;

import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Schickt in Tests mehrere Anfragen gleichzeitig, wie ein Doppelklick oder zwei Geräte.
 */
public final class ParallelRequests {

    private ParallelRequests() {
    }

    /**
     * Startet alle Anfragen gleichzeitig in virtuellen Threads und wartet auf alle.
     *
     * @param count   Anzahl der Anfragen
     * @param request Anfrage Nummer {@code i}, liefert den Statuscode
     * @return Statuscodes in der Reihenfolge der Nummern
     * @throws InterruptedException wenn das Warten unterbrochen wird
     */
    public static List<Integer> run(int count, IntUnaryOperator request) throws InterruptedException {
        int[] results = new int[count];
        List<Thread> threads = IntStream.range(0, count)
                .mapToObj(i -> Thread.ofVirtual().start(() -> {
                    results[i] = request.applyAsInt(i);
                }))
                .toList();
        for (Thread thread : threads) {
            thread.join();
        }
        return IntStream.of(results).boxed().toList();
    }
}
