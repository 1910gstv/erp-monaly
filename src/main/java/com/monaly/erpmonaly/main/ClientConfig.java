package com.monaly.erpmonaly.main;

import com.monaly.erpmonaly.application.gateways.clients.ClientEntityMapper;
import com.monaly.erpmonaly.application.gateways.clients.ClientGateway;
import com.monaly.erpmonaly.infra.gateways.clients.ClientRepositoryGateway;
import com.monaly.erpmonaly.infra.persistence.ClientRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClientConfig {

    @Bean
    ClientGateway clientGateway(ClientRepository clientRepository, ClientEntityMapper clientEntityMapper) {
        return new ClientRepositoryGateway(clientRepository, clientEntityMapper);
    }

    @Bean
    ClientEntityMapper clientEntityMapper() {
        return new ClientEntityMapper();
    }

}
