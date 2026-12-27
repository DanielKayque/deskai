package com.ai.deskai.adapters.out.persistence.repository;

import com.ai.deskai.adapters.out.persistence.entity.TicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaTicketCustomerRepository extends JpaRepository<TicketEntity, UUID> {

    Optional<TicketEntity> findByUserIdAndIdempotencyKey(UUID userId, UUID idempotencyKey);

    Optional<TicketEntity> findById(UUID ticketId);
}
