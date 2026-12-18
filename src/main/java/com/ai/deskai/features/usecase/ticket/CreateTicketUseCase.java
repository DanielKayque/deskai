package com.ai.deskai.features.usecase.ticket;

import com.ai.deskai.domain.repository.UserRepository;
import com.ai.deskai.features.auth.UserAuthenticated;
import com.ai.deskai.adapters.in.web.dto.ticket.CreateTicketResponse;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.domain.repository.TicketRepository;
import com.ai.deskai.features.command.ticket.CreateTicketCommand;
import com.ai.deskai.features.command.ticket.RequestHashGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class CreateTicketUseCase {

    private final TicketRepository repository;
    private final UserRepository userRepository;

    public CreateTicketUseCase(TicketRepository ticketRepository, UserRepository userRepository) {
        this.repository = ticketRepository;
        this.userRepository = userRepository;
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

       return repository.save(ticket);
    }
}