package de.htw.kbe.support;

import java.util.Map;

/**
 * Gültige Avatare aus dem Starter-Set für {@code @QuarkusTest}s.
 */
public final class TestAvatars {

    private TestAvatars() {
    }

    /**
     * Ein Avatar mit allen Pflicht-Ebenen aus dem Starter-Set.
     *
     * @param mouth Mund aus dem Starter-Set, damit sich zwei Avatare unterscheiden lassen
     * @return Anfrage für {@code PUT /api/me/avatar} und {@code /api/me/avatars}
     */
    public static Map<String, Object> starter(String mouth) {
        Map<String, String> parts = Map.of("BACKGROUND", "background_grid_studio", "BODY", "body_base",
                "FACE", "eyes_wide", "MOUTH", mouth, "OUTFIT", "outfit_sweater_blue_jeans");
        return Map.of("parts", parts, "skinTone", "SKIN_2", "hairColor", "DARK_BROWN", "eyeColor", "DARK_BROWN");
    }

    /**
     * Ein Avatar mit allen Pflicht-Ebenen aus dem Starter-Set und lächelndem Mund.
     *
     * @return Anfrage für {@code PUT /api/me/avatar} und {@code /api/me/avatars}
     */
    public static Map<String, Object> starter() {
        return starter("mouth_smile");
    }
}
