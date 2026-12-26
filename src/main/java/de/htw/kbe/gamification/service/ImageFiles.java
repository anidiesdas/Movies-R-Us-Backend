package de.htw.kbe.gamification.service;

import de.htw.kbe.common.InvalidInputException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Prüft Bilder, die die Verwaltung hochlädt: nur WebP oder PNG und höchstens 2 MB.
 */
final class ImageFiles {

    /** Größte erlaubte Bilddatei in Byte (2 MB). */
    static final int MAX_BYTES = 2 * 1024 * 1024;

    private static final String TOO_LARGE = "Das Bild darf höchstens 2 MB groß sein.";
    private static final String WRONG_TYPE = "Bitte ein Bild als WebP oder PNG hochladen.";
    private static final String PNG = "image/png";
    private static final String WEBP = "image/webp";
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] WEBP_MARK = "WEBP".getBytes(StandardCharsets.US_ASCII);
    private static final int WEBP_MARK_OFFSET = 8;

    private ImageFiles() {
    }

    /**
     * Prüft die Größe und erkennt das Format eines Bildes an seinen ersten Bytes.
     *
     * @param data Bilddaten
     * @return {@code image/png} oder {@code image/webp}
     * @throws InvalidInputException wenn das Bild zu groß ist oder ein anderes Format hat
     */
    static String contentType(byte[] data) {
        if (data.length > MAX_BYTES) {
            throw new InvalidInputException(TOO_LARGE);
        }
        if (startsWith(data, 0, PNG_SIGNATURE)) {
            return PNG;
        }
        if (startsWith(data, 0, RIFF) && startsWith(data, WEBP_MARK_OFFSET, WEBP_MARK)) {
            return WEBP;
        }
        throw new InvalidInputException(WRONG_TYPE);
    }

    private static boolean startsWith(byte[] data, int offset, byte[] prefix) {
        return data.length >= offset + prefix.length
                && Arrays.equals(data, offset, offset + prefix.length, prefix, 0, prefix.length);
    }
}
