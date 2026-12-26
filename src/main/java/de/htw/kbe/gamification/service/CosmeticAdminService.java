package de.htw.kbe.gamification.service;

import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.gamification.dto.CosmeticAdminResponse;
import de.htw.kbe.gamification.dto.CosmeticCreateRequest;
import de.htw.kbe.gamification.dto.CosmeticImageData;
import de.htw.kbe.gamification.dto.CosmeticOrderRequest;
import de.htw.kbe.gamification.dto.CosmeticUpdateRequest;
import de.htw.kbe.gamification.dto.Rarity;
import de.htw.kbe.gamification.dto.UnlockType;
import de.htw.kbe.gamification.entity.Cosmetic;
import de.htw.kbe.gamification.entity.CosmeticImage;
import de.htw.kbe.gamification.entity.Milestone;
import de.htw.kbe.gamification.repository.CosmeticImageRepository;
import de.htw.kbe.gamification.repository.CosmeticRepository;
import de.htw.kbe.gamification.repository.MilestoneRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Verwaltung der Cosmetics: anlegen, ändern, an- und ausschalten, sortieren, mit Meilensteinen verbinden und
 * Bilder hochladen. Nur für die Verwaltung (Rolle {@code admin}); das Bild selbst ist öffentlich.
 *
 * <p>Schlüssel und Ebene bleiben nach dem Anlegen fest, weil gespeicherte Avatare sie benutzen. Statt zu
 * löschen schaltet man ein Teil aus: Es wird nicht mehr angeboten, wer es trägt, behält es.
 */
@ApplicationScoped
public class CosmeticAdminService {

    /** Größte erlaubte Bilddatei in Byte (2 MB). */
    public static final int MAX_IMAGE_BYTES = 2 * 1024 * 1024;

    private static final Logger LOG = Logger.getLogger(CosmeticAdminService.class);
    private static final String NOT_FOUND = "Dieses Teil gibt es nicht.";
    private static final String NO_IMAGE = "Für dieses Teil wurde kein Bild hochgeladen.";
    private static final String TAKEN = "Diesen Schlüssel gibt es schon.";
    private static final String MILESTONE_MISSING = "Bitte einen Meilenstein wählen, der das Teil freischaltet.";
    private static final String MILESTONE_UNKNOWN = "Diesen Meilenstein gibt es nicht.";
    private static final String ORDER_INCOMPLETE = "Bitte jedes Teil dieser Ebene genau einmal angeben.";
    private static final String IMAGE_TOO_LARGE = "Das Bild darf höchstens 2 MB groß sein.";
    private static final String IMAGE_TYPE = "Bitte ein Bild als WebP oder PNG hochladen.";
    private static final String PNG = "image/png";
    private static final String WEBP = "image/webp";
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] WEBP_MARK = "WEBP".getBytes(StandardCharsets.US_ASCII);
    private static final int WEBP_MARK_OFFSET = 8;

    private final CosmeticRepository cosmetics;
    private final MilestoneRepository milestones;
    private final CosmeticImageRepository images;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param cosmetics  Cosmetics
     * @param milestones Meilensteine
     * @param images     hochgeladene Bilder
     * @param clock      Uhr
     */
    public CosmeticAdminService(CosmeticRepository cosmetics, MilestoneRepository milestones,
            CosmeticImageRepository images, Clock clock) {
        this.cosmetics = cosmetics;
        this.milestones = milestones;
        this.images = images;
        this.clock = clock;
    }

    /**
     * Alle Cosmetics nach Ebene und Reihenfolge, auch ausgeschaltete.
     *
     * @return Liste
     */
    @Transactional
    public List<CosmeticAdminResponse> list() {
        Map<Long, Instant> versions = images.versions();
        return cosmetics.listSorted().stream().map(cosmetic -> toResponse(cosmetic, versions)).toList();
    }

    /**
     * Legt ein Teil am Ende seiner Ebene an.
     *
     * @param request Daten
     * @return angelegtes Teil
     * @throws ConflictException     wenn es den Schlüssel schon gibt
     * @throws InvalidInputException wenn der Meilenstein fehlt oder unbekannt ist
     */
    @Transactional
    public CosmeticAdminResponse create(CosmeticCreateRequest request) {
        if (cosmetics.findByKey(request.key()).isPresent()) {
            throw new ConflictException(TAKEN);
        }
        Instant now = clock.instant();
        Cosmetic cosmetic = new Cosmetic(request.key(), request.category(),
                cosmetics.maxSortOrder(request.category()) + SortOrder.STEP, now);
        apply(cosmetic, request.rarity(), request.unlockType(), request.milestoneKey(), request.nameDe(),
                request.nameEn(), request.enabled(), now);
        cosmetic.blockHairBack(request.blocksHairBack());
        cosmetic.describeHair(request.hair());
        cosmetic.place(request.placement());
        cosmetics.persist(cosmetic);
        LOG.infof("Created cosmetic %s", cosmetic.getKey());
        return toResponse(cosmetic, images.versions());
    }

    /**
     * Ändert ein Teil; Schlüssel und Ebene bleiben.
     *
     * @param key     Schlüssel
     * @param request Daten
     * @return geändertes Teil
     * @throws ResourceNotFoundException wenn es das Teil nicht gibt
     * @throws InvalidInputException     wenn der Meilenstein fehlt oder unbekannt ist
     */
    @Transactional
    public CosmeticAdminResponse update(String key, CosmeticUpdateRequest request) {
        Cosmetic cosmetic = find(key);
        apply(cosmetic, request.rarity(), request.unlockType(), request.milestoneKey(), request.nameDe(),
                request.nameEn(), request.enabled(), clock.instant());
        cosmetic.blockHairBack(request.blocksHairBack());
        cosmetic.describeHair(request.hair());
        cosmetic.place(request.placement());
        LOG.infof("Updated cosmetic %s", key);
        return toResponse(cosmetic, images.versions());
    }

    /**
     * Setzt die Reihenfolge der Teile einer Ebene.
     *
     * @param request Ebene und alle ihre Schlüssel in der neuen Reihenfolge
     * @return alle Cosmetics in der neuen Reihenfolge
     * @throws InvalidInputException wenn ein Schlüssel der Ebene fehlt, doppelt oder fremd ist
     */
    @Transactional
    public List<CosmeticAdminResponse> reorder(CosmeticOrderRequest request) {
        Map<String, Cosmetic> byKey = cosmetics.findByCategory(request.category()).stream()
                .collect(Collectors.toMap(Cosmetic::getKey, Function.identity()));
        Instant now = clock.instant();
        SortOrder.apply(request.keys(), byKey, ORDER_INCOMPLETE,
                (cosmetic, position) -> cosmetic.moveTo(position, now));
        LOG.infof("Reordered cosmetics of %s", request.category());
        return list();
    }

    /**
     * Speichert oder ersetzt das Bild eines Teils. Erkannt wird das Format an den ersten Bytes, nicht an
     * einer Angabe des Browsers.
     *
     * @param key  Schlüssel
     * @param data Bilddaten
     * @return Teil mit neuem Bildpfad
     * @throws ResourceNotFoundException wenn es das Teil nicht gibt
     * @throws InvalidInputException     wenn das Bild zu groß oder weder WebP noch PNG ist
     */
    @Transactional
    public CosmeticAdminResponse putImage(String key, byte[] data) {
        Cosmetic cosmetic = find(key);
        if (data.length > MAX_IMAGE_BYTES) {
            throw new InvalidInputException(IMAGE_TOO_LARGE);
        }
        String contentType = contentType(data);
        Instant now = clock.instant();
        CosmeticImage image = images.findByCosmetic(cosmetic.getId())
                .orElseGet(() -> new CosmeticImage(cosmetic.getId(), now));
        image.replace(contentType, data, now);
        images.persist(image);
        LOG.infof("Stored image for cosmetic %s (%d bytes)", key, data.length);
        return toResponse(cosmetic, images.versions());
    }

    /**
     * Entfernt das hochgeladene Bild; danach zeichnet das Frontend wieder sein eigenes.
     *
     * @param key Schlüssel
     * @throws ResourceNotFoundException wenn es das Teil oder kein Bild gibt
     */
    @Transactional
    public void deleteImage(String key) {
        Cosmetic cosmetic = find(key);
        if (!images.deleteByCosmetic(cosmetic.getId())) {
            throw new ResourceNotFoundException(NO_IMAGE);
        }
        LOG.infof("Deleted image of cosmetic %s", key);
    }

    /**
     * Bild eines Teils zum Ausliefern.
     *
     * @param key Schlüssel
     * @return Bild
     * @throws ResourceNotFoundException wenn es das Teil oder kein Bild gibt
     */
    @Transactional
    public CosmeticImageData image(String key) {
        Cosmetic cosmetic = find(key);
        CosmeticImage image = images.findByCosmetic(cosmetic.getId())
                .orElseThrow(() -> new ResourceNotFoundException(NO_IMAGE));
        return new CosmeticImageData(image.getContentType(), image.getData(), image.getUpdatedAt());
    }

    /**
     * Format eines Bildes an seinen ersten Bytes.
     *
     * @param data Bilddaten
     * @return {@code image/png} oder {@code image/webp}
     * @throws InvalidInputException bei anderen Formaten
     */
    static String contentType(byte[] data) {
        if (startsWith(data, 0, PNG_SIGNATURE)) {
            return PNG;
        }
        if (startsWith(data, 0, RIFF) && startsWith(data, WEBP_MARK_OFFSET, WEBP_MARK)) {
            return WEBP;
        }
        throw new InvalidInputException(IMAGE_TYPE);
    }

    private static boolean startsWith(byte[] data, int offset, byte[] prefix) {
        return data.length >= offset + prefix.length
                && Arrays.equals(data, offset, offset + prefix.length, prefix, 0, prefix.length);
    }

    private Cosmetic find(String key) {
        return cosmetics.findByKey(key).orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
    }

    private void apply(Cosmetic cosmetic, Rarity rarity, UnlockType unlockType, String milestoneKey, String nameDe,
            String nameEn, boolean enabled, Instant now) {
        Milestone milestone = null;
        if (unlockType == UnlockType.MILESTONE) {
            if (milestoneKey == null || milestoneKey.isBlank()) {
                throw new InvalidInputException(MILESTONE_MISSING);
            }
            milestone = milestones.findByKey(milestoneKey)
                    .orElseThrow(() -> new InvalidInputException(MILESTONE_UNKNOWN));
        }
        cosmetic.update(rarity, unlockType, milestone, nameDe.strip(), nameEn.strip(), enabled, now);
    }

    private static CosmeticAdminResponse toResponse(Cosmetic cosmetic, Map<Long, Instant> versions) {
        Milestone milestone = cosmetic.getMilestone();
        return new CosmeticAdminResponse(cosmetic.getKey(), cosmetic.getCategory(), cosmetic.getRarity(),
                cosmetic.getUnlockType(), milestone == null ? null : milestone.getKey(), cosmetic.getNameDe(),
                cosmetic.getNameEn(), cosmetic.isEnabled(), cosmetic.getSortOrder(),
                AvatarService.imageUrl(cosmetic.getKey(), versions.get(cosmetic.getId())),
                cosmetic.isBlockingHairBack(), cosmetic.getHairTraits(), cosmetic.getPlacement());
    }
}
