package com.monaly.erpmonaly.infra.gateways.clients;

import com.monaly.erpmonaly.application.DTOs.clients.CreateClientRequest;
import com.monaly.erpmonaly.application.gateways.clients.ClientEntityMapper;
import com.monaly.erpmonaly.application.gateways.clients.ClientGateway;
import com.monaly.erpmonaly.application.gateways.products.ProductEntityMapper;
import com.monaly.erpmonaly.domain.entities.clients.Client;
import com.monaly.erpmonaly.infra.persistence.ClientEntity;
import com.monaly.erpmonaly.infra.persistence.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.UUID;

@Repository
public class ClientRepositoryGateway implements ClientGateway {

    private final ClientRepository clientRepository;
    private final ClientEntityMapper clientEntityMapper;

    public ClientRepositoryGateway(ClientRepository clientRepository, ClientEntityMapper clientEntityMapper) {
        this.clientRepository = clientRepository;
        this.clientEntityMapper = clientEntityMapper;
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

        System.out.println("Print 1: " + entity);

        ClientEntity clientSaved = clientRepository.save(entity);
        System.out.println("Print 2: " + clientSaved);

        return clientEntityMapper.toDomain(clientSaved);
    }

    @Override
    public Page<Client> listAllByCompanyId(UUID companyId, String name, String document, Pageable pageable) {
        return clientRepository.findAllByCompanyId(companyId, name, document, pageable).map(clientEntityMapper::toDomain);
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
