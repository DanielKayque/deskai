package com.ai.deskai.features.auth;

import com.ai.deskai.domain.model.Email;

import java.util.UUID;

public record UserAuthenticated(UUID keycloakId, String preferredUsername, Email email) {
}
