package com.monaly.erpmonaly.application.usecases.client;

import com.monaly.erpmonaly.application.DTOs.clients.ClientResponse;
import com.monaly.erpmonaly.application.gateways.clients.ClientGateway;
import com.monaly.erpmonaly.domain.entities.clients.Client;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ListClientUseCase {
    private final ClientGateway clientGateway;

    public ListClientUseCase(ClientGateway clientGateway) {
        this.clientGateway = clientGateway;
    }

    public Page<ClientResponse> listAll(UserEntity userEntity, int page, int size, String name, String document) {
        UUID companyId = userEntity.getCompanyId();
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        return clientGateway.listAllByCompanyId(companyId, name, document, pageable).map(client -> new ClientResponse(client.getId(), client.getName(), client.getLastname(), client.getDocument(), client.getEmail(), client.getPhone()));
    };
}
