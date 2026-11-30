package com.ai.deskai.adapters.out.persistence.repository;

import com.ai.deskai.adapters.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaCustomerRepository extends JpaRepository<CustomerEntity, UUID> {

    @Query("""
            SELECT c
             FROM CustomerEntity c 
             WHERE c.cpf = :cpf OR c.email = :email OR c.phone = :phone
            """)
    List<CustomerEntity> findByCpfOrEmailOrPhone(
            @Param("cpf")
            String cpf,
            @Param("email")
            String email,
            @Param("phone")
            String phone);
}