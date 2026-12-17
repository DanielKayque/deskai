package com.ai.deskai.adapters.in.web.dto.ticket;

import com.ai.deskai.domain.model.Cpf;
import jakarta.validation.constraints.NotBlank;

public record CreateTicketRequest(
        @NotBlank
        String description,
        @NotBlank
        String title
) {
}
