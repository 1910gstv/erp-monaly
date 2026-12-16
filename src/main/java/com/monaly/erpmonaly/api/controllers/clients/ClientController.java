package com.monaly.erpmonaly.api.controllers.clients;

import com.monaly.erpmonaly.application.DTOs.clients.ClientResponse;
import com.monaly.erpmonaly.application.DTOs.clients.CreateClientRequest;
import com.monaly.erpmonaly.application.usecases.client.CreateClientUseCase;
import com.monaly.erpmonaly.application.usecases.client.ListClientUseCase;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("clients")
public class ClientController {

    private final CreateClientUseCase createClientUseCase;
    private final ListClientUseCase listClientUseCase;

    public ClientController(CreateClientUseCase createClientUseCase, ListClientUseCase listClientUseCase) {
        this.createClientUseCase = createClientUseCase;
        this.listClientUseCase = listClientUseCase;
    }

    @PostMapping("/create")
    public ClientResponse create(@Valid @RequestBody CreateClientRequest request, @AuthenticationPrincipal UserEntity userEntity) throws Exception{
        return createClientUseCase.createClient(request, userEntity);
    }

    @GetMapping("/all")
    public Page<ClientResponse> findAll(
            @AuthenticationPrincipal UserEntity userEntity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String document
    ) throws Exception{
        return listClientUseCase.listAll(userEntity, page, size, name, document);
    }
}
