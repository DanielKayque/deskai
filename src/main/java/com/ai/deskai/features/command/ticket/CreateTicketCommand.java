package com.ai.deskai.features.command.ticket;

import java.util.UUID;

public record CreateTicketCommand(UUID idempotencyKey, String title, String description) {
}
