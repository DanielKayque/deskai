package com.ai.deskai.features.usecase;

import com.ai.deskai.adapters.in.web.dto.CreateCustomerResponse;
import com.ai.deskai.domain.exception.CustomerAlreadyExistsException;
import com.ai.deskai.domain.model.Cpf;
import com.ai.deskai.domain.model.Customer;
import com.ai.deskai.domain.model.Email;
import com.ai.deskai.domain.repository.CustomerRepository;
import com.ai.deskai.features.command.CreateCustomerCommand;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class CustomerUseCaseTest {

    @InjectMocks
    private CustomerUseCase useCase;

    @Mock
    private CustomerRepository repository;

    CreateCustomerCommand command;

    Customer customer;

    @BeforeEach
    void setUp(){
        command = new CreateCustomerCommand(
                "Daniel",
                new Email("daniel@daniel.com"),
                new Cpf("11111111111"),
                "11988888888");

        customer = new Customer(
                UUID.randomUUID(),
                command.name(),
                command.email(),
                command.cpf(),
                command.phone(),
                Instant.now()
        );
    }

    @Test
    void shouldCreateCustomerWithSuccessfully(){
        Mockito.when(repository.save(Mockito.any(Customer.class))).thenReturn(customer);
        Mockito.when(repository.findByCpfOrEmailOrPhone(command.cpf(), command.email(), command.phone())).thenReturn(List.of());

        CreateCustomerResponse result = useCase.execute(command);

        Mockito.verify(repository, Mockito.times(1)).save(Mockito.any(Customer.class));
        Mockito.verify(repository, Mockito.times(1)).findByCpfOrEmailOrPhone(command.cpf(), command.email(), command.phone());
        Assertions.assertEquals(result.name(), customer.getName());
    }

    @Test
    void shouldNotCreateCustomerWithAlreadyExists(){
        Mockito.when(repository.findByCpfOrEmailOrPhone(command.cpf(), command.email(), command.phone())).thenReturn(List.of(customer));

        Assertions.assertThrows(CustomerAlreadyExistsException.class, () -> useCase.execute(command));
    }
}
