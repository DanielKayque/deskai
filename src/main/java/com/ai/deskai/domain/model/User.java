package com.ai.deskai.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class User {
    private UUID id;
    private String keycloakId;
    private String preferredName;
    private Email email;
    private Instant createdAt;

    public User(UUID id, String keycloakId, String preferredName, Email email, Instant createdAt) {
        this.id = id;
        this.keycloakId = keycloakId;
        this.preferredName = preferredName;
        this.email = email;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public String getPreferredName() {
        return preferredName;
    }

    public Email getEmail() {
        return email;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
