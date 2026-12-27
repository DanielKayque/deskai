package com.ai.deskai.features.port.out.ai;

import com.ai.deskai.domain.model.Ticket;

public interface TicketPriorityClassifier {

    /**
     * Sugere a classificação de um ticket com uma justificativa
     *
     * @throws PriorityClassificationException
     *
     */
    PriorityClassification evaluate(Ticket ticket);
}
