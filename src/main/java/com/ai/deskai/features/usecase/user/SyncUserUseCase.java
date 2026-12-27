package com.ai.deskai.features.usecase.user;

import com.ai.deskai.domain.model.User;
import com.ai.deskai.domain.repository.UserRepository;
import com.ai.deskai.features.auth.UserAuthenticated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class SyncUserUseCase {

    private final UserRepository repository;

    public SyncUserUseCase(UserRepository userRepository) {
        this.repository = userRepository;
    }

    @Transactional
    public User execute(UserAuthenticated authenticated) {

        return repository.findByKeycloakId(authenticated.keycloakId())
                .orElseGet(() -> repository.save(new User(
                        UUID.randomUUID(),
                        authenticated.keycloakId(),
                        authenticated.preferredUsername(),
                        authenticated.email(),
                        Instant.now()))
                );
    }
}
