package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.gamification.dto.AvatarLookRequest;
import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.dto.HairColor;
import de.htw.kbe.gamification.entity.AvatarLook;
import de.htw.kbe.gamification.repository.AvatarLookRepository;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class AvatarLookServiceTest {

    private static final long USER_ID = 7L;
    private static final String DRESS = "outfit_dress_red";
    private static final String NAME = "Kinoabend";

    private AvatarLookRepository looks;
    private AvatarLookService service;

    @BeforeEach
    void setUp() {
        looks = mock(AvatarLookRepository.class);
        MoviesRusConfig config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        when(config.avatar().maxLooks()).thenReturn(20);
        service = new AvatarLookService(looks, mock(AvatarService.class), config);
    }

    @Test
    void create_withBody_throwsInvalidInput() {
        Map<CosmeticCategory, String> parts = outfit();
        parts.put(CosmeticCategory.BODY, "body_base");

        InvalidInputException error = assertThrows(InvalidInputException.class,
                () -> service.create(USER_ID, request(NAME, parts)));

        assertEquals("Zu einem Outfit gehören nur Haare, Kleidung, Schuhe und Zubehör.", error.getMessage());
        verify(looks, never()).persist(any(AvatarLook.class));
    }

    @Test
    void create_withoutOutfit_throwsInvalidInput() {
        Map<CosmeticCategory, String> parts = new EnumMap<>(CosmeticCategory.class);
        parts.put(CosmeticCategory.HAIR_FRONT, "hair_medium");

        InvalidInputException error = assertThrows(InvalidInputException.class,
                () -> service.create(USER_ID, request(NAME, parts)));

        assertEquals("Ein Outfit braucht Kleidung.", error.getMessage());
        verify(looks, never()).lockForUser(USER_ID);
    }

    @Test
    void create_whenLimitReached_locksBeforeCountingAndThrowsConflict() {
        when(looks.countByUser(USER_ID)).thenReturn(20L);

        ConflictException error = assertThrows(ConflictException.class,
                () -> service.create(USER_ID, request(NAME, outfit())));

        assertEquals("Du kannst höchstens 20 Outfits speichern.", error.getMessage());
        InOrder order = inOrder(looks);
        order.verify(looks).lockForUser(USER_ID);
        order.verify(looks).countByUser(USER_ID);
        verify(looks, never()).persist(any(AvatarLook.class));
    }

    private static Map<CosmeticCategory, String> outfit() {
        Map<CosmeticCategory, String> parts = new EnumMap<>(CosmeticCategory.class);
        parts.put(CosmeticCategory.OUTFIT, DRESS);
        return parts;
    }

    private static AvatarLookRequest request(String name, Map<CosmeticCategory, String> parts) {
        return new AvatarLookRequest(name, parts, HairColor.CHESTNUT);
    }
}
