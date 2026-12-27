package com.ai.deskai.adapters.out.persistence.mapper;

import com.ai.deskai.adapters.out.persistence.entity.EvaluatedTicketsEntity;
import com.ai.deskai.domain.model.EvaluatedTicket;
import org.springframework.stereotype.Component;

@Component
public class EvaluatedTicketMapper {

    public EvaluatedTicket toDomain(EvaluatedTicketsEntity ticket){
        return new EvaluatedTicket(
                ticket.getId(),
                ticket.getTicketId(),
                ticket.getEvaluatedAt(),
                ticket.getAiPriority(),
                ticket.getAiJustification(),
                ticket.getAiModel(),
                ticket.getFinalPriority(),
                ticket.getFinalJustification(),
                ticket.getReviewedBy(),
                ticket.getReviewedAt(),
                ticket.getStatus()
        );
    }

    public EvaluatedTicketsEntity toEntity(EvaluatedTicket ticket){
        return new EvaluatedTicketsEntity(
                ticket.getId(),
                ticket.getTicketId(),
                ticket.getEvaluatedAt(),
                ticket.getAiPriority(),
                ticket.getAiJustification(),
                ticket.getAiModel(),
                ticket.getFinalPriority(),
                ticket.getFinalJustification(),
                ticket.getReviewedBy(),
                ticket.getReviewedAt(),
                ticket.getStatus()
        );
    }
}
