package de.htw.kbe.gamification.dto;

/**
 * Welten des Spielfelds; alle zehn Level beginnt die nächste.
 */
public enum World {
    /** Level 1 bis 10. */
    CINEMA_HALL("Kinosaal"),
    /** Level 11 bis 20. */
    DRIVE_IN("Autokino"),
    /** Level 21 bis 30. */
    FILM_STUDIO("Filmstudio"),
    /** Level 31 bis 40. */
    FILM_FESTIVAL("Filmfestival"),
    /** Level 41 bis 50. */
    WALK_OF_FAME("Walk of Fame"),
    /** Level 51 bis 60. */
    SCI_FI_STATION("Sci-Fi-Station"),
    /** Level 61 bis 70. */
    HAUNTED_CASTLE("Gruselschloss"),
    /** Level 71 bis 80. */
    WESTERN_TOWN("Western-Stadt"),
    /** Level 81 bis 90. */
    ANIMATION_WORLD("Animationswelt"),
    /** Level 91 bis 100. */
    OSCAR_GALA("Oscar-Gala");

    /** Level je Welt. */
    public static final int LEVELS_PER_WORLD = 10;

    private final String displayName;

    World(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Deutscher Name der Welt für die Oberfläche.
     *
     * @return Name
     */
    public String displayName() {
        return displayName;
    }

    /**
     * Die Welt, in der ein Level liegt.
     *
     * @param level Level ab 1
     * @return Welt; ab Level 91 immer die letzte
     */
    public static World ofLevel(int level) {
        int index = Math.max(0, level - 1) / LEVELS_PER_WORLD;
        World[] worlds = values();
        return worlds[Math.min(index, worlds.length - 1)];
    }
}
