package com.ai.deskai.adapters.in.web.controller.ticket;

import com.ai.deskai.adapters.in.web.dto.ticket.CreateTicketResponse;
import com.ai.deskai.adapters.in.web.security.JwtUserExtractor;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.features.auth.UserAuthenticated;
import com.ai.deskai.adapters.in.web.dto.ticket.CreateTicketRequest;
import com.ai.deskai.features.command.ticket.CreateTicketCommand;
import com.ai.deskai.features.usecase.ticket.CreateTicketUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/tickets")
public class CreateTicketController {

    private final CreateTicketUseCase useCase;

    public CreateTicketController(CreateTicketUseCase createTicketUseCase) {
        this.useCase = createTicketUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateTicketResponse createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader("X-Idempotency-Key") UUID idempotencyKey
    ) {
        UserAuthenticated authenticated = JwtUserExtractor.extract(jwt);

      Ticket ticket =  useCase.execute(authenticated, new CreateTicketCommand(idempotencyKey, request.title(), request.description()));

      return new CreateTicketResponse(
              ticket.getId(),
              ticket.getTitle(),
              ticket.getDescription(),
              ticket.getCreatedAt()
      );
    }
}