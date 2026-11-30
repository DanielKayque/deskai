package com.ai.deskai.adapters.out.persistence;

import com.ai.deskai.adapters.out.persistence.mapper.CustomerMapper;
import com.ai.deskai.adapters.out.persistence.repository.JpaCustomerRepository;
import com.ai.deskai.domain.model.Customer;
import com.ai.deskai.domain.repository.CustomerRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CustomerRepositoryAdapter implements CustomerRepository {
    private final JpaCustomerRepository repository;
    private final CustomerMapper mapper;

    public CustomerRepositoryAdapter(JpaCustomerRepository repository, CustomerMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Customer save(Customer customer) {
        var entity = mapper.toEntity(customer);
        var saved = repository.save(entity);

        return mapper.toDomain(saved);
    }

    // TODO: Implement findByCpf query using JpaCustomerRepository and add email/phone uniqueness checks
    @Override
    public Optional<Customer> findByCpf(String cpf) {
        return Optional.empty();
    }
}
