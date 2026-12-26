package de.htw.kbe.social.dto;

/**
 * Beziehung der angemeldeten Person zu einem Profil.
 */
public enum FriendshipState {
    /** Das eigene Profil. */
    SELF,
    /** Keine Freundschaft und keine Anfrage. */
    NONE,
    /** Die angemeldete Person hat angefragt, die andere hat noch nicht angenommen. */
    REQUEST_SENT,
    /** Die andere Person hat angefragt. */
    REQUEST_RECEIVED,
    /** Befreundet. */
    FRIENDS
}
