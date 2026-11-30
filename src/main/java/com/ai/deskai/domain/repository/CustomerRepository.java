package com.ai.deskai.domain.repository;

import com.ai.deskai.domain.model.Cpf;
import com.ai.deskai.domain.model.Customer;
import com.ai.deskai.domain.model.Email;

import java.util.List;

public interface CustomerRepository {

    Customer save(Customer customer);

    List<Customer> findByCpfOrEmailOrPhone(Cpf cpf, Email email, String phone);
}
