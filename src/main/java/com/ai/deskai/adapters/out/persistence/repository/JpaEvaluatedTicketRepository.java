package com.ai.deskai.adapters.out.persistence.repository;

import com.ai.deskai.adapters.out.persistence.entity.EvaluatedTicketsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaEvaluatedTicketRepository extends JpaRepository<EvaluatedTicketsEntity, UUID> {

    Optional<EvaluatedTicketsEntity> findByTicketId(UUID ticketId);
}
