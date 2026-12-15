package com.monaly.erpmonaly.domain.entities.clients;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

import java.time.OffsetDateTime;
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
        String phone,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime deletedAt
) {

    public Client(UUID id,
                  UUID companyId,
                  String name,
                  String lastname,
                  String email,
                  String document,
                  String phone,
                  OffsetDateTime createdAt,
                  OffsetDateTime updatedAt,
                  OffsetDateTime deletedAt
                  ) {
        this.id = id;
        this.companyId = companyId;
        this.name = name;
        this.lastname = lastname;
        this.email = email;
        this.document = document;
        this.phone = phone;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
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
