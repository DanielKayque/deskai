package com.ai.deskai.features.usecase.ticket;

import java.util.UUID;

public record TicketCreatedEvent(UUID ticketId, String description) {
}
