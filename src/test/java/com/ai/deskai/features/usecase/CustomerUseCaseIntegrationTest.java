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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@SpringBootTest
@Testcontainers
public class CustomerUseCaseIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine")
            .withDatabaseName("deskai")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private CustomerRepository repository;

    @Autowired
    private CustomerUseCase useCase;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    CreateCustomerCommand command;

    Customer customer;

    @BeforeEach
    void setUp(){
        jdbcTemplate.execute("TRUNCATE TABLE customers RESTART IDENTITY CASCADE");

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
                Instant.now());
    }

    @Test
    void shouldSaveAndPersistCustomer(){
        CreateCustomerResponse result = useCase.execute(command);

        List<Customer> data = repository.findByCpfOrEmailOrPhone(command.cpf(), command.email(), command.phone());

        Assertions.assertEquals(result.name(), data.getFirst().getName());
        Assertions.assertEquals(result.email(), data.getFirst().getEmail().email());
    }

    @Test
    void shouldThrowCustomerAlreadyExists(){
        repository.save(customer);

        Assertions.assertThrows(CustomerAlreadyExistsException.class, () -> useCase.execute(command));
    }
}
