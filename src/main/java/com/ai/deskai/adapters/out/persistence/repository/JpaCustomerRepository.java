package com.ai.deskai.adapters.out.persistence.repository;

import com.ai.deskai.adapters.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

// TODO: Add query methods for findByCpf, existsByEmail, and existsByPhone
@Repository
public interface JpaCustomerRepository extends JpaRepository<CustomerEntity, UUID> {
}
