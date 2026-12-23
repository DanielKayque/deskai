package com.ai.deskai.adapters.out.ai;

import com.ai.deskai.domain.model.TicketPriority;

public record TicketPriorityAiResponse(
        TicketPriority priority,
        String justification
) {
}
