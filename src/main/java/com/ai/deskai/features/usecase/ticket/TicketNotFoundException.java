package com.ai.deskai.features.usecase.ticket;

import java.util.UUID;

/**
 * O ticket referenciado não existe. É um erro definitivo: tentar de novo não faz o ticket passar a existir.
 */
public class TicketNotFoundException extends RuntimeException {

    private final UUID ticketId;

    public TicketNotFoundException(UUID ticketId) {
        super("Ticket not found");
        this.ticketId = ticketId;
    }

    public UUID getTicketId() {
        return ticketId;
    }
}
