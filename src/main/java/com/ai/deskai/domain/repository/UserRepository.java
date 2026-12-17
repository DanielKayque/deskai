package com.ai.deskai.domain.repository;

import com.ai.deskai.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findByKeycloakId(UUID keycloakId);

    User save(User user);
}
