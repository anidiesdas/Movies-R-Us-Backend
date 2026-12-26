package de.htw.kbe.social.entity;

import de.htw.kbe.social.dto.FriendshipStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Freundschaft zweier Personen, zuerst als Anfrage. Die Nutzer-IDs sind einfache Spalten, weil {@code users} dem
 * Modul {@code user} gehört.
 */
@Entity
@Table(name = "friendships")
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requester_id", nullable = false, updatable = false)
    private long requesterId;

    @Column(name = "addressee_id", nullable = false, updatable = false)
    private long addresseeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FriendshipStatus state;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected Friendship() {
        // für Hibernate
    }

    /**
     * Erstellt eine Anfrage.
     *
     * @param requesterId wer anfragt
     * @param addresseeId wer gefragt wird
     */
    public Friendship(long requesterId, long addresseeId) {
        this.requesterId = requesterId;
        this.addresseeId = addresseeId;
        this.state = FriendshipStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public long getRequesterId() {
        return requesterId;
    }

    public long getAddresseeId() {
        return addresseeId;
    }

    public FriendshipStatus getState() {
        return state;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Die andere Person der Freundschaft.
     *
     * @param userId eine der beiden Personen
     * @return die jeweils andere
     */
    public long otherThan(long userId) {
        return requesterId == userId ? addresseeId : requesterId;
    }

    /**
     * Nimmt die Anfrage an.
     *
     * @param now Zeitpunkt des Annehmens
     */
    public void accept(Instant now) {
        this.state = FriendshipStatus.ACCEPTED;
        this.acceptedAt = now;
    }
}
