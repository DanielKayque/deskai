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
    public CreateTicketResponse execute(UserAuthenticated user, CreateTicketCommand command) {
        var userFound = userRepository.findByKeycloakId(user.keycloakId()).orElseThrow(() -> new IllegalStateException("User not found"));

        Optional<Ticket> ticketAlreadyExists = repository.findByUserIdAndIdempotencyKey(userFound.getId(), command.idempotencyKey());

        if (ticketAlreadyExists.isPresent()) {
            String hash = RequestHashGenerator.generateHash(command);

            if (ticketAlreadyExists.get().getRequestHash().equals(hash)) {
                var ticket = ticketAlreadyExists.get();

                return new CreateTicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCreatedAt()
                );

            } else {
                throw new IdempotencyKeyConflict("Idempotency-Key already exists with different request");
            }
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

        var saved = repository.save(ticket);

        return new CreateTicketResponse(
                saved.getId(),
                saved.getTitle(),
                saved.getDescription(),
                saved.getCreatedAt()
        );
    }
}