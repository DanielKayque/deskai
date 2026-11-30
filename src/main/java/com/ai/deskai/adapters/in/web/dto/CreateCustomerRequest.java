package com.ai.deskai.adapters.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

// TODO: Replace @NotNull with @NotBlank on String fields
public record CreateCustomerRequest(
        @NotNull
        String name,

        @Email
        @NotNull
        String email,

        @NotNull
        String cpf,

        @NotNull
        String phone) {
}
