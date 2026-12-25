package de.htw.kbe.group.dto;

import java.util.Set;

/**
 * Kennzahlen zu den Gruppen einer Person für Regeln anderer Module, z. B. Meilensteine.
 *
 * @param largestGroup      Mitglieder der größten eigenen Gruppe, 0 ohne Gruppe
 * @param foundedWithOthers ob einer selbst gegründeten Gruppe noch jemand angehört
 * @param otherMemberIds    alle anderen Personen aus den eigenen Gruppen
 */
public record GroupFacts(int largestGroup, boolean foundedWithOthers, Set<Long> otherMemberIds) {

    /** Kennzahlen ohne Gruppe. */
    public static final GroupFacts NONE = new GroupFacts(0, false, Set.of());
}
