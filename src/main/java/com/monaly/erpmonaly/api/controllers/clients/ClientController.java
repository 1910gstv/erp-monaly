package com.monaly.erpmonaly.api.controllers.clients;

import com.monaly.erpmonaly.application.DTOs.clients.ClientResponse;
import com.monaly.erpmonaly.application.DTOs.clients.CreateClientRequest;
import com.monaly.erpmonaly.application.DTOs.products.CreateProductRequest;
import com.monaly.erpmonaly.application.usecases.client.CreateClientUseCase;
import com.monaly.erpmonaly.domain.entities.products.Product;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("clients")
public class ClientController {

    private final CreateClientUseCase createClientUseCase;

    public ClientController(CreateClientUseCase createClientUseCase) {
        this.createClientUseCase = createClientUseCase;
    }

    @PostMapping("/create")
    public ClientResponse create(@Valid @RequestBody CreateClientRequest request, @AuthenticationPrincipal UserEntity userEntity) throws Exception{
        return createClientUseCase.createClient(request, userEntity);
    }
}
