package com.ai.deskai.domain.repository;

import com.ai.deskai.domain.model.Cpf;
import com.ai.deskai.domain.model.Customer;

import java.util.Optional;

public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findByCpf(String cpf);
}
