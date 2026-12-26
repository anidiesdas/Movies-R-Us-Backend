package de.htw.kbe.gamification.resource;

import de.htw.kbe.gamification.dto.UploadedImageData;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.EntityTag;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;

/**
 * Antworten für hochgeladene Bilder mit {@code ETag} und Browser-Cache.
 */
final class ImageResponses {

    private static final int ONE_DAY_SECONDS = 24 * 60 * 60;

    private ImageResponses() {
    }

    /**
     * Bild oder {@code 304}, wenn der Browser es schon hat.
     *
     * @param image   Bild
     * @param request Anfrage, für {@code If-None-Match}
     * @return Antwort
     */
    static Response of(UploadedImageData image, Request request) {
        EntityTag tag = new EntityTag(String.valueOf(image.updatedAt().toEpochMilli()));
        CacheControl cache = new CacheControl();
        cache.setMaxAge(ONE_DAY_SECONDS);
        Response.ResponseBuilder notModified = request.evaluatePreconditions(tag);
        if (notModified != null) {
            return notModified.cacheControl(cache).build();
        }
        return Response.ok(image.data(), image.contentType()).tag(tag).cacheControl(cache).build();
    }
}
