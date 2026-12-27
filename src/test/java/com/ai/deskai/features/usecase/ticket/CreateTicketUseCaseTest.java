package com.ai.deskai.features.usecase.ticket;

import com.ai.deskai.domain.model.Email;
import com.ai.deskai.domain.model.OutboxEvent;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.domain.model.TicketEvent;
import com.ai.deskai.domain.model.User;
import com.ai.deskai.domain.repository.OutboxEventRepository;
import com.ai.deskai.domain.repository.TicketRepository;
import com.ai.deskai.domain.repository.UserRepository;
import com.ai.deskai.features.auth.UserAuthenticated;
import com.ai.deskai.features.command.ticket.CreateTicketCommand;
import com.ai.deskai.features.command.ticket.RequestHashGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class CreateTicketUseCaseTest {

    @InjectMocks
    private CreateTicketUseCase useCase;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OutboxEventRepository outboxEventRepository;

    private UserAuthenticated authenticated;
    private User user;
    private CreateTicketCommand command;

    @BeforeEach
    void setUp() {
        UUID keycloakId = UUID.fromString("696c2d9a-3a7f-4b12-b585-1f5a7a8fed90");

        authenticated = new UserAuthenticated(keycloakId, "Daniel Kayque", new Email("daniel@daniel.com"));
        user = new User(
                UUID.fromString("696c2d9a-3a7f-4b12-b585-1f5a7a8fed89"),
                keycloakId,
                "Daniel Kayque",
                new Email("daniel@daniel.com"),
                Instant.now()
        );
        command = new CreateTicketCommand(UUID.randomUUID(), "Erro no login", "Não consigo acessar o sistema");

        Mockito.when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
    }

    @Test
    public void shouldSaveTicketAndTicketCreatedEventWhenTicketIsNew() {
        Mockito.when(ticketRepository.findByUserIdAndIdempotencyKey(user.getId(), command.idempotencyKey()))
                .thenReturn(Optional.empty());
        Mockito.when(ticketRepository.save(Mockito.any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = useCase.execute(authenticated, command);

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        Mockito.verify(outboxEventRepository).save(captor.capture());
        OutboxEvent event = captor.getValue();

        Assertions.assertEquals(TicketEvent.TICKET_CREATED, event.getEventType());
        Assertions.assertEquals(result.getId(), event.getAggregateId());          // agregado = ticket, não user
        Assertions.assertEquals(Map.of("ticketId", result.getId().toString()), event.getPayload()); // payload thin
        Assertions.assertNull(event.getPublishedAt());
        Assertions.assertEquals(0, event.getAttempts());

        Assertions.assertEquals(user.getId(), result.getUserId());
        Mockito.verify(ticketRepository).save(Mockito.any(Ticket.class));
    }

    @Test
    public void shouldReturnExistingTicketWithoutNewEventWhenSameRequestIsRepeated() {
        Ticket existing = new Ticket(
                UUID.randomUUID(),
                user.getId(),
                command.title(),
                Instant.now(),
                command.description(),
                RequestHashGenerator.generateHash(command),
                command.idempotencyKey()
        );
        Mockito.when(ticketRepository.findByUserIdAndIdempotencyKey(user.getId(), command.idempotencyKey()))
                .thenReturn(Optional.of(existing));

        Ticket result = useCase.execute(authenticated, command);

        Assertions.assertSame(existing, result);
        Mockito.verify(ticketRepository, Mockito.never()).save(Mockito.any(Ticket.class));
        Mockito.verify(outboxEventRepository, Mockito.never()).save(Mockito.any(OutboxEvent.class));
    }

    @Test
    public void shouldThrowConflictWithoutNewEventWhenSameKeyHasDifferentRequest() {
        Ticket existing = new Ticket(
                UUID.randomUUID(),
                user.getId(),
                "Outro título",
                Instant.now(),
                "Outra descrição",
                RequestHashGenerator.generateHash(new CreateTicketCommand(command.idempotencyKey(), "Outro título", "Outra descrição")),
                command.idempotencyKey()
        );
        Mockito.when(ticketRepository.findByUserIdAndIdempotencyKey(user.getId(), command.idempotencyKey()))
                .thenReturn(Optional.of(existing));

        Assertions.assertThrows(IdempotencyKeyConflict.class, () -> useCase.execute(authenticated, command));

        Mockito.verify(ticketRepository, Mockito.never()).save(Mockito.any(Ticket.class));
        Mockito.verify(outboxEventRepository, Mockito.never()).save(Mockito.any(OutboxEvent.class));
    }
}
