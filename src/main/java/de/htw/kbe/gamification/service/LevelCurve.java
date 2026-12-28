package de.htw.kbe.gamification.service;

/**
 * Exponentielle Level-Kurve: Jeder Aufstieg kostet um einen festen Faktor mehr XP als der vorige. Alle
 * Schwellen stehen in {@code docs/level.md}.
 *
 * @param base     XP für den Aufstieg von Level 1 auf 2
 * @param growth   Faktor, um den jeder weitere Aufstieg teurer wird
 * @param maxLevel höchstes Level
 */
record LevelCurve(int base, double growth, int maxLevel) {

    /**
     * XP für den Aufstieg auf das nächste Level, auf ganze Punkte gerundet.
     *
     * @param level Level ab 1
     * @return XP
     */
    long costAfter(int level) {
        return Math.round(base * Math.pow(growth, level - 1.0));
    }

    /**
     * XP, ab denen ein Level gilt.
     *
     * @param level Level ab 1
     * @return Summe aller Aufstiege bis zu diesem Level
     */
    long xpFor(int level) {
        long xp = 0;
        for (int step = 1; step < level; step++) {
            xp += costAfter(step);
        }
        return xp;
    }

    /**
     * Level zu einer Punktzahl.
     *
     * @param xp Erfahrungspunkte insgesamt
     * @return Level zwischen 1 und {@code maxLevel}
     */
    int levelOf(long xp) {
        int level = 1;
        long next = costAfter(level);
        while (level < maxLevel && next <= xp) {
            level++;
            next += costAfter(level);
        }
        return level;
    }
}
