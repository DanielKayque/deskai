package com.ai.deskai.adapters.in.web.controller;

import com.ai.deskai.adapters.in.web.dto.CreateCustomerRequest;
import com.ai.deskai.adapters.in.web.dto.CreateCustomerResponse;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CreateCustomerResponse createCustomer(@RequestBody @Valid CreateCustomerRequest request){
        var command = new CreateCustomerCommand(request.name(), new Email(request.email()), new Cpf(request.cpf()), request.phone());

        return useCase.execute(command);
    }
}
