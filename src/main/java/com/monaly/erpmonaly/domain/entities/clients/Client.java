package com.monaly.erpmonaly.domain.entities.clients;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

import java.util.UUID;

public record Client(
        UUID id,
        @NotBlank(message = "O campo companyId é obrigatório")
        UUID companyId,
        @NotBlank(message = "O campo nome é obrigatório")
        String name,
        String lastname,
        @Email
        String email,
        @CPF
        String document,
        String phone
) {

    public Client(UUID id,
                  UUID companyId,
                  String name,
                  String lastname,
                  String email,
                  String document,
                  String phone) {
        this.id = id;
        this.companyId = companyId;
        this.name = name;
        this.lastname = lastname;
        this.email = email;
        this.document = document;
        this.phone = phone;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public String getName() {
        return name;
    }

    public String getLastname() {
        return lastname;
    }

    public String getEmail() {
        return email;
    }

    public String getDocument() {
        return document;
    }

    public String getPhone() {
        return phone;
    }
}
