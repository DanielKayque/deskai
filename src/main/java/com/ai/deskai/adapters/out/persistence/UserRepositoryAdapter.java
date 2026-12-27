package com.ai.deskai.adapters.out.persistence;

import com.ai.deskai.adapters.out.persistence.mapper.UserMapper;
import com.ai.deskai.adapters.out.persistence.repository.JpaUserRepository;
import com.ai.deskai.domain.model.User;
import com.ai.deskai.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryAdapter implements UserRepository {
    private final JpaUserRepository repository;
    private final UserMapper mapper;

    public UserRepositoryAdapter(JpaUserRepository repository, UserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findByKeycloakId(UUID keycloakId) {
        return repository.findByKeycloakId(keycloakId).map(mapper::toDomain);
    }

    @Override
    public User save(User user) {
        var entity = mapper.toEntity(user);
        var saved = repository.save(entity);

        return mapper.toDomain(saved);
    }
}
