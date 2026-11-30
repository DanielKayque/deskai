package com.ai.deskai.features.usecase;

import com.ai.deskai.domain.exception.CustomerAlreadyExistsException;
import com.ai.deskai.domain.model.Customer;
import com.ai.deskai.domain.repository.CustomerRepository;
import com.ai.deskai.features.command.CreateCustomerCommand;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class CustomerUseCase {
    private final CustomerRepository repository;

    public CustomerUseCase(CustomerRepository repository) {
        this.repository = repository;
    }

    // TODO: Annotate with @Transactional, validate duplicate email and phone, and add unit tests
    public void execute(CreateCustomerCommand command){
        if (repository.findByCpf(command.cpf().value()).isPresent()){
            throw new CustomerAlreadyExistsException("Customer already exists with this CPF " + command.cpf().value());
        }

        Customer customer = new Customer(
                UUID.randomUUID(),
                command.name(),
                command.email(),
                command.cpf(),
                command.phone(),
                Instant.now()
        );

        repository.save(customer);
    }
}
