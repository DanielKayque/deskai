package com.ai.deskai.features.usecase.user;

import com.ai.deskai.domain.model.Email;
import com.ai.deskai.domain.model.User;
import com.ai.deskai.domain.repository.UserRepository;
import com.ai.deskai.features.auth.UserAuthenticated;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class SyncUserUseCaseTest {

    @InjectMocks
    private SyncUserUseCase useCase;

    @Mock
    private UserRepository repository;

    UserAuthenticated authenticated;

    User user;

    @BeforeEach
    void setUp(){
        authenticated = new UserAuthenticated(
                UUID.fromString("696c2d9a-3a7f-4b12-b585-1f5a7a8fed90"),
                "Daniel Kayque",
                new Email("daniel@daniel.com")
        );

        user = new User(
                UUID.fromString("696c2d9a-3a7f-4b12-b585-1f5a7a8fed89"),
                UUID.fromString("696c2d9a-3a7f-4b12-b585-1f5a7a8fed90"),
                "Daniel Kayque",
                new Email("daniel@daniel.com"),
                Instant.now()
        );
    }

    @Test
    public void shouldReturnUserWhenSynced(){
        Mockito.when(repository.findByKeycloakId(authenticated.keycloakId())).thenReturn(Optional.of(user));

        var result = useCase.execute(authenticated);

        Assertions.assertEquals(user.getEmail(), result.getEmail());
        Assertions.assertEquals(user.getId(), result.getId());
        Assertions.assertEquals(user.getKeycloakId(), result.getKeycloakId());

        Mockito.verify(repository, Mockito.never()).save(Mockito.any(User.class));
    }

    @Test
    public void shouldCreateUserWhenNotSynced(){
        Mockito.when(repository.findByKeycloakId(authenticated.keycloakId())).thenReturn(Optional.empty());
        Mockito.when(repository.save(Mockito.any(User.class))).thenReturn(user);

        var result = useCase.execute(authenticated);

        Mockito.verify(repository, Mockito.times(1)).save(Mockito.any(User.class));
        Assertions.assertSame(user, result);
    }
}
