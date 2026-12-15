package com.monaly.erpmonaly.application.usecases.client;

import com.monaly.erpmonaly.application.DTOs.clients.ClientResponse;
import com.monaly.erpmonaly.application.DTOs.clients.CreateClientRequest;
import com.monaly.erpmonaly.application.gateways.clients.ClientGateway;
import com.monaly.erpmonaly.domain.entities.clients.Client;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateClientUseCase {
    private final ClientGateway clientGateway;

    public CreateClientUseCase(ClientGateway clientGateway) {
        this.clientGateway = clientGateway;
    }

    public ClientResponse createClient(CreateClientRequest request, UserEntity userEntity){
        UUID companyId = userEntity.getCompanyId();
        Client clientSaved = clientGateway.create(request, companyId);
        return new ClientResponse(
                clientSaved.id(),
                clientSaved.name(),
                clientSaved.lastname(),
                clientSaved.document(),
                clientSaved.email(),
                clientSaved.phone()
        );
    }
}
