package com.ai.deskai.adapters.out.persistence.mapper;

import com.ai.deskai.adapters.out.persistence.entity.CustomerEntity;
import com.ai.deskai.domain.model.Cpf;
import com.ai.deskai.domain.model.Customer;
import com.ai.deskai.domain.model.Email;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerEntity toEntity(Customer customer){
        return CustomerEntity.builder()
                .id(customer.getId())
                .name(customer.getName())
                .cpf(customer.getCpf().value())
                .phone(customer.getPhone())
                .email(customer.getEmail().email())
                .createdAt(customer.getCreatedAt())
                .build();
    }

    public Customer toDomain(CustomerEntity customer){
        return new Customer(
                customer.getId(),
                customer.getName(),
                new Email(customer.getEmail()),
                new Cpf(customer.getCpf()),
                customer.getPhone(),
                customer.getCreatedAt()
        );
    }
}