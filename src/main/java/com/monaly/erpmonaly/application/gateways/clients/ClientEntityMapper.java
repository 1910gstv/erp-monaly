package com.monaly.erpmonaly.application.gateways.clients;

import com.monaly.erpmonaly.domain.entities.clients.Client;
import com.monaly.erpmonaly.infra.persistence.ClientEntity;

public class ClientEntityMapper {
    public ClientEntity toEntity(Client clientObjectMain){
        return new ClientEntity(
                clientObjectMain.id(),
                clientObjectMain.companyId(),
                clientObjectMain.name(),
                clientObjectMain.lastname(),
                clientObjectMain.document(),
                clientObjectMain.email(),
                clientObjectMain.phone(),
                clientObjectMain.createdAt(),
                clientObjectMain.updatedAt(),
                clientObjectMain.deletedAt()
        );
    };

    public Client toDomain(ClientEntity entity){
        return new Client(
                entity.getId(),
                entity.getCompanyId(),
                entity.getName(),
                entity.getLastname(),
                entity.getDocument(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    };
}
