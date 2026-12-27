package com.ai.deskai.adapters.in.web.dto.ticket;

import java.time.Instant;
import java.util.UUID;

public record CreateTicketResponse(UUID id, String title, String description, Instant createdAt) {
}
