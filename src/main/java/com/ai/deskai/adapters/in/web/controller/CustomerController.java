package com.ai.deskai.adapters.in.web.controller;

import com.ai.deskai.adapters.in.web.dto.CreateCustomerRequest;
import com.ai.deskai.domain.model.Cpf;
import com.ai.deskai.domain.model.Email;
import com.ai.deskai.features.command.CreateCustomerCommand;
import com.ai.deskai.features.usecase.CustomerUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerUseCase useCase;

    public CustomerController(CustomerUseCase useCase) {
        this.useCase = useCase;
    }

    // TODO: Return 201 Created (with response DTO / Location header) instead of void and add integration tests
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void createCustomer(@RequestBody @Valid CreateCustomerRequest request){
        var command = new CreateCustomerCommand(request.name(), new Email(request.email()), new Cpf(request.cpf()), request.phone());

        useCase.execute(command);
    }
}
