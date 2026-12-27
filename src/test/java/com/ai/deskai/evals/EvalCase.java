package com.ai.deskai.evals;

import com.ai.deskai.domain.model.TicketPriority;

/**
 * Um caso do gabarito. {@code expected} é a prioridade decidida por uma pessoa e nunca é enviada à IA.
 */
public record EvalCase(
        String id,
        String title,
        String description,
        TicketPriority expected,
        String reason
) {
}
