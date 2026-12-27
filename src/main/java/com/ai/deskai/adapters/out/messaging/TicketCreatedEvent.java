package com.ai.deskai.adapters.out.messaging;

import java.util.UUID;

public record TicketCreatedEvent(UUID ticketId, String customerId, String description) {
}
