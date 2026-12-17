package de.htw.kbe.common.config;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import java.time.Clock;

/**
 * Stellt die Uhr bereit, damit Services die aktuelle Zeit injiziert bekommen und Tests sie festlegen
 * können.
 */
public class ClockProducer {

    /**
     * Uhr in UTC.
     *
     * @return Systemuhr in UTC
     */
    @Produces
    @Singleton
    public Clock clock() {
        return Clock.systemUTC();
    }
}
