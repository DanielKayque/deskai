package com.ai.deskai.features.port.out.ai;

import com.ai.deskai.domain.model.TicketPriority;

public record PriorityClassification(
        TicketPriority aiPriority,
        String aiJustification,
        String aiModel
) {
}
