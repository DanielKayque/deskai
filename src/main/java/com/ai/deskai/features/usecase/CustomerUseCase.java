package com.ai.deskai.features.usecase;

import com.ai.deskai.adapters.in.web.dto.CreateCustomerResponse;
import com.ai.deskai.domain.exception.CustomerAlreadyExistsException;
import com.ai.deskai.domain.model.Customer;
import com.ai.deskai.domain.repository.CustomerRepository;
import com.ai.deskai.features.command.CreateCustomerCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class CustomerUseCase {
    private final CustomerRepository repository;

    public CustomerUseCase(CustomerRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CreateCustomerResponse execute(CreateCustomerCommand command){

        var check = repository.findByCpfOrEmailOrPhone(command.cpf(), command.email(), command.phone());

        if (!check.isEmpty()){
            throw new CustomerAlreadyExistsException("Customer already exists");
        }

        Customer customer = new Customer(
                UUID.randomUUID(),
                command.name(),
                command.email(),
                command.cpf(),
                command.phone(),
                Instant.now()
        );

        Customer result = repository.save(customer);

        return new CreateCustomerResponse(result.getName(), result.getEmail().email());
    }
}
