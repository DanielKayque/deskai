package com.ai.deskai.adapters.out.persistence.mapper;

import com.ai.deskai.adapters.out.persistence.entity.UserEntity;
import com.ai.deskai.domain.model.Email;
import com.ai.deskai.domain.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserEntity toEntity(User user) {
        return UserEntity.builder()
                .id(user.getId())
                .keycloakId(user.getKeycloakId())
                .preferredName(user.getPreferredName())
                .email(user.getEmail().email())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public User toDomain(UserEntity user) {
        return new User(
                user.getId(),
                user.getKeycloakId(),
                user.getPreferredName(),
                new Email(user.getEmail()),
                user.getCreatedAt()
        );
    }
}
