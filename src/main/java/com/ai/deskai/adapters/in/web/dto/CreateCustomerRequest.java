package com.ai.deskai.adapters.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateCustomerRequest(
        @NotBlank(message = "Name cannot be null")
        String name,

        @Email(message = "Invalid email format")
        @NotBlank(message = "Email cannot be null")
        String email,

        @NotBlank(message = "CPF cannot be null")
        String cpf,

        @NotBlank(message = "Phone cannot be null")
        String phone) {
}
