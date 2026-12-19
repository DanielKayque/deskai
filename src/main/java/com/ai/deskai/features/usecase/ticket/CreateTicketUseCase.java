package com.ai.deskai.features.usecase.ticket;

import com.ai.deskai.domain.model.OutboxEvent;
import com.ai.deskai.domain.model.TicketEvent;
import com.ai.deskai.domain.repository.OutboxEventRepository;
import com.ai.deskai.domain.repository.UserRepository;
import com.ai.deskai.features.auth.UserAuthenticated;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.domain.repository.TicketRepository;
import com.ai.deskai.features.command.ticket.CreateTicketCommand;
import com.ai.deskai.features.command.ticket.RequestHashGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class CreateTicketUseCase {

    private final TicketRepository repository;
    private final UserRepository userRepository;
    private final ObjectMapper mapper;
    private final OutboxEventRepository outboxEventRepository;

    public CreateTicketUseCase(TicketRepository ticketRepository, UserRepository userRepository, ObjectMapper mapper, OutboxEventRepository outboxEvent) {
        this.repository = ticketRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.outboxEventRepository = outboxEvent;
    }

    @Transactional
    public Ticket execute(UserAuthenticated user, CreateTicketCommand command) {
        var userFound = userRepository.findByKeycloakId(user.keycloakId()).orElseThrow(() -> new IllegalStateException("User not found"));

        Optional<Ticket> existing = repository.findByUserIdAndIdempotencyKey(userFound.getId(), command.idempotencyKey());

        if (existing.isPresent()) {
            String hash = RequestHashGenerator.generateHash(command);
            Ticket ticket = existing.get();

            if (!existing.get().getRequestHash().equals(hash)) {
                throw new IdempotencyKeyConflict("Idempotency-Key already exists with different request");
            }
            return ticket;
        }

        Ticket ticket = new Ticket(
                UUID.randomUUID(),
                userFound.getId(),
                command.title(),
                Instant.now(),
                command.description(),
                RequestHashGenerator.generateHash(command),
                command.idempotencyKey()
        );

        Map<String, Object> payload = Map.of("ticketId", ticket.getId().toString());

        OutboxEvent outboxEvent = new OutboxEvent(
                UUID.randomUUID(),
                ticket.getId(),
                payload,
                Instant.now(),
                null,
                0,
                TicketEvent.TICKET_CREATED
        );

        outboxEventRepository.save(outboxEvent);

       return repository.save(ticket);


    }
}