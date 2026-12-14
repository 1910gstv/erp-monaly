package com.monaly.erpmonaly.application.gateways.clients;

import com.monaly.erpmonaly.domain.entities.clients.Client;
import org.springframework.data.domain.Page;

public interface ClientGateway {
    Client create();
    Page<Client> listAll();
    Client listByIdOrDocument();
}
