package com.monaly.erpmonaly.application.DTOs.clients;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public record CreateClientRequest(
        @NotBlank
        @Size(max = 150)
        String name,
        @NotBlank
        @Size(max = 150)
        String lastname,
        @NotBlank
        @CPF(message = "CNPJ inválido")
        String cpf,
        String email,
        String phone
) {
}
