package de.htw.kbe.support;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.IntSupplier;

/**
 * Schickt dieselbe Anfrage mehrmals gleichzeitig ab, z. B. für Doppelklicks oder zwei Geräte.
 */
public final class Concurrently {

    private static final long TIMEOUT_SECONDS = 60;

    private Concurrently() {
    }

    /**
     * Startet {@code times} Aufrufe, die alle gleichzeitig loslaufen.
     *
     * @param times   Anzahl gleichzeitiger Aufrufe
     * @param request Aufruf, der den HTTP-Status zurückgibt
     * @return Status aller Aufrufe
     */
    public static List<Integer> statuses(int times, IntSupplier request) {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(times)) {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < times; i++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return request.getAsInt();
                }));
            }
            start.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> future : futures) {
                statuses.add(future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            }
            return statuses;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Wie oft ein Status vorkommt.
     *
     * @param statuses Status
     * @param status   gesuchter Status
     * @return Anzahl
     */
    public static long count(List<Integer> statuses, int status) {
        return statuses.stream().filter(value -> value == status).count();
    }
}
