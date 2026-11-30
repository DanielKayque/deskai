package com.ai.deskai.features.command;

import com.ai.deskai.domain.model.Cpf;
import com.ai.deskai.domain.model.Email;

public record CreateCustomerCommand(
        String name,
        Email email,
        Cpf cpf,
        String phone
) {
}
