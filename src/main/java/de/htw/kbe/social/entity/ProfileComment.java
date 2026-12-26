package de.htw.kbe.social.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Kommentar auf dem Profil einer Person.
 */
@Entity
@Table(name = "profile_comments")
public class ProfileComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profile_user_id", nullable = false, updatable = false)
    private long profileUserId;

    @Column(name = "author_id", nullable = false, updatable = false)
    private long authorId;

    @Column(nullable = false, updatable = false)
    private String body;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected ProfileComment() {
        // für Hibernate
    }

    /**
     * Erstellt einen Kommentar.
     *
     * @param profileUserId auf wessen Profil
     * @param authorId      wer schreibt
     * @param body          Text
     */
    public ProfileComment(long profileUserId, long authorId, String body) {
        this.profileUserId = profileUserId;
        this.authorId = authorId;
        this.body = body;
    }

    public Long getId() {
        return id;
    }

    public long getProfileUserId() {
        return profileUserId;
    }

    public long getAuthorId() {
        return authorId;
    }

    public String getBody() {
        return body;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
