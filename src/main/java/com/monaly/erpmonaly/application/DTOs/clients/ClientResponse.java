package com.monaly.erpmonaly.application.DTOs.clients;

import java.util.UUID;

public record ClientResponse(
        UUID id,
        String name,
        String lastname,
        String document,
        String email,
        String phone
) {
}
