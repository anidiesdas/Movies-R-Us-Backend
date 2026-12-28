package de.htw.kbe.gamification.service;

import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.gamification.dto.AvatarLookRequest;
import de.htw.kbe.gamification.dto.AvatarLookResponse;
import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.entity.AvatarLook;
import de.htw.kbe.gamification.repository.AvatarLookRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.jboss.logging.Logger;

/**
 * Gespeicherte Outfits: Haare, Kleidung, Schuhe und Zubehör mit Haarfarbe unter einem Namen.
 *
 * <p>Anziehen ist Sache des Frontends: Es übernimmt die Teile in den Entwurf des Avatars, gespeichert wird wie
 * immer mit {@code PUT /api/me/avatar}. Deshalb gelten beim Speichern eines Outfits dieselben Regeln wie beim
 * Avatar: nur freigeschaltete Teile, keine Haare hinten zu kurzen Frisuren. Gleichzeitige Anfragen derselben
 * Person laufen nacheinander, damit die Höchstzahl auch bei doppelten Klicks gilt.
 */
@ApplicationScoped
public class AvatarLookService {

    private static final Logger LOG = Logger.getLogger(AvatarLookService.class);
    private static final String NOT_FOUND = "Dieses Outfit gibt es nicht.";
    private static final String NOT_WEARABLE = "Zu einem Outfit gehören nur Haare, Kleidung, Schuhe und Zubehör.";
    private static final String MISSING = "Ein Outfit braucht Kleidung.";
    private static final String TOO_MANY = "Du kannst höchstens %d Outfits speichern.";

    private final AvatarLookRepository looks;
    private final AvatarService avatars;
    private final MoviesRusConfig config;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param looks   gespeicherte Outfits
     * @param avatars Avatare (prüft die Teile)
     * @param config  Einstellungen
     */
    public AvatarLookService(AvatarLookRepository looks, AvatarService avatars, MoviesRusConfig config) {
        this.looks = looks;
        this.avatars = avatars;
        this.config = config;
    }

    /**
     * Eigene Outfits, neueste zuerst.
     *
     * @param userId angemeldete Person
     * @return Outfits
     */
    @Transactional
    public List<AvatarLookResponse> list(long userId) {
        return looks.listByUser(userId).stream().map(AvatarLookService::toResponse).toList();
    }

    /**
     * Speichert ein Outfit.
     *
     * @param userId  angemeldete Person
     * @param request Name, Teile und Haarfarbe
     * @return gespeichertes Outfit
     * @throws InvalidInputException wenn eine Kategorie nicht zum Outfit gehört, die Kleidung fehlt oder
     *                               ein Teil gesperrt ist
     * @throws ConflictException     wenn schon die Höchstzahl an Outfits gespeichert ist
     */
    @Transactional
    public AvatarLookResponse create(long userId, AvatarLookRequest request) {
        Map<CosmeticCategory, String> parts = request.parts();
        if (!parts.keySet().stream().allMatch(CosmeticCategory::wearable)) {
            throw new InvalidInputException(NOT_WEARABLE);
        }
        if (!parts.containsKey(CosmeticCategory.OUTFIT)) {
            throw new InvalidInputException(MISSING);
        }
        int max = config.avatar().maxLooks();
        looks.lockForUser(userId);
        if (looks.countByUser(userId) >= max) {
            throw new ConflictException(TOO_MANY.formatted(max));
        }
        Map<String, String> stored = avatars.checkedParts(userId, parts, avatars.wornParts(userId));
        AvatarLook look = new AvatarLook(userId, request.name().strip(), stored, request.hairColor());
        looks.persist(look);
        LOG.debugf("Saved look of user %d", userId);
        return toResponse(look);
    }

    /**
     * Löscht ein eigenes Outfit.
     *
     * @param userId angemeldete Person
     * @param id     ID des Outfits
     * @throws ResourceNotFoundException wenn es das Outfit nicht gibt oder es jemand anderem gehört
     */
    @Transactional
    public void delete(long userId, long id) {
        AvatarLook look = looks.findOwn(userId, id).orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
        looks.delete(look);
    }

    private static AvatarLookResponse toResponse(AvatarLook look) {
        Map<CosmeticCategory, String> parts = new EnumMap<>(CosmeticCategory.class);
        look.getParts().forEach((category, key) -> parts.put(CosmeticCategory.valueOf(category), key));
        return new AvatarLookResponse(look.getId(), look.getName(), parts, look.getHairColor(), look.getCreatedAt());
    }
}
