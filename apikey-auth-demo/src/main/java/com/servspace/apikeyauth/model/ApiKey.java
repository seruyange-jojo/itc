package com.servspace.apikeyauth.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Persisted representation of an API key.
 *
 * IMPORTANT: we never store the raw key. Only a SHA-256 hash of it is
 * persisted, the same way you would never store a plaintext password.
 * The raw key is only ever shown once, at creation time.
 */
@Entity
@Table(name = "api_keys")
public class ApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable label so an admin can tell keys apart (e.g. "mobile-app-prod"). */
    @Column(nullable = false)
    private String label;

    /** SHA-256 hex digest of the raw API key. Unique so lookups are O(1) via index. */
    @Column(nullable = false, unique = true, length = 64)
    private String hashedKey;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected ApiKey() {
        // JPA
    }

    public ApiKey(String label, String hashedKey) {
        this.label = label;
        this.hashedKey = hashedKey;
    }

    public Long getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getHashedKey() {
        return hashedKey;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
