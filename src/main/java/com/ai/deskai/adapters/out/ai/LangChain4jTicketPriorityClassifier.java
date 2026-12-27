package com.ai.deskai.adapters.out.ai;

import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.features.port.out.ai.PriorityClassification;
import com.ai.deskai.features.port.out.ai.PriorityClassificationException;
import com.ai.deskai.features.port.out.ai.TicketPriorityClassifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LangChain4jTicketPriorityClassifier implements TicketPriorityClassifier {

    private final TicketPriorityAiAgent agent;
    private final String modelName;

    public LangChain4jTicketPriorityClassifier(
            TicketPriorityAiAgent agent,
            @Value("${openai.model}") String modelName
    ) {
        this.agent = agent;
        this.modelName = modelName;
    }

    @Override
    public PriorityClassification evaluate(Ticket ticket) {
        TicketPriorityAiResponse response;

        try {
            response = agent.evaluate(ticket.getTitle(), ticket.getDescription());
        } catch (RuntimeException e) {
            throw new PriorityClassificationException("Erro ao classificar o ticket: " + ticket.getId(), e);
        }

        if (response == null || response.priority() == null
                || response.justification() == null || response.justification().isBlank()) {
            throw new PriorityClassificationException("Resposta inválida da IA para o ticket " + ticket.getId(), null);
        }

        return new PriorityClassification(response.priority(), response.justification(), modelName);

    }
}
