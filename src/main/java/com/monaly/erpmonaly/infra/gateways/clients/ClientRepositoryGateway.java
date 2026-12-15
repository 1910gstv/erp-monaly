package com.monaly.erpmonaly.infra.gateways.clients;

import com.monaly.erpmonaly.application.DTOs.clients.CreateClientRequest;
import com.monaly.erpmonaly.application.gateways.clients.ClientGateway;
import com.monaly.erpmonaly.domain.entities.clients.Client;
import com.monaly.erpmonaly.infra.persistence.ClientEntity;
import com.monaly.erpmonaly.infra.persistence.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.UUID;

@Repository
public class ClientRepositoryGateway implements ClientGateway {

    private final ClientRepository clientRepository;

    public ClientRepositoryGateway(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Client create(CreateClientRequest request, UUID companyId) {
        UUID id = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();

        ClientEntity entity = new ClientEntity(
                id,
                companyId,
                request.name(),
                request.lastname(),
                request.cpf(),
                request.email(),
                request.phone(),
                now,
                now,
                null
        );

        ClientEntity clientSaved = clientRepository.save(entity);

        return new Client(
                clientSaved.getId(),
                clientSaved.getCompanyId(),
                clientSaved.getName(),
                clientSaved.getLastname(),
                clientSaved.getEmail(),
                clientSaved.getDocument(),
                clientSaved.getPhone(),
                clientSaved.getCreatedAt(),
                clientSaved.getUpdatedAt(),
                clientSaved.getDeletedAt()
        );
    }

    @Override
    public Page<Client> listAllByCompanyId(UUID companyId) {
        return null;
    }

    @Override
    public Client findByIdAndCompanyId(UUID id, UUID companyId) {
        return null;
    }

    @Override
    public Client findByDocumentAndCompanyId(String document, UUID companyId) {
        return null;
    }
}
