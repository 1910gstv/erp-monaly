package com.monaly.erpmonaly.application.gateways.clients;

import com.monaly.erpmonaly.application.DTOs.clients.CreateClientRequest;
import com.monaly.erpmonaly.domain.entities.clients.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ClientGateway {
    Client create(CreateClientRequest request, UUID companyId);

    Page<Client> listAllByCompanyId(UUID companyId, String name, String document, Pageable pageable);

    Client findByIdAndCompanyId(UUID id, UUID companyId);

    Client findByDocumentAndCompanyId(String document, UUID companyId);
}
