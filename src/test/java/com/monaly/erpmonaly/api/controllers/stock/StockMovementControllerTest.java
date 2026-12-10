package com.monaly.erpmonaly.api.controllers.stock;

import com.monaly.erpmonaly.application.DTOs.stock.CreateStockMovementRequest;
import com.monaly.erpmonaly.application.usecases.stockmovement.CreateStockMovementUseCase;
import com.monaly.erpmonaly.domain.entities.stock.StockMovement;
import com.monaly.erpmonaly.domain.enums.UserRole;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import com.monaly.erpmonaly.infra.persistence.UserRepository;
import com.monaly.erpmonaly.infra.security.SecurityConfig;
import com.monaly.erpmonaly.infra.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StockMovementController.class)
@Import(SecurityConfig.class)
class StockMovementControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateStockMovementUseCase createStockMovementUseCase;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void rejectsUnauthenticatedMovementCreation() throws Exception {
        mockMvc.perform(post("/stock-movements/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEntryRequest()))
                .andExpect(status().isUnauthorized());

        verify(createStockMovementUseCase, never())
                .create(any(CreateStockMovementRequest.class), any(UserEntity.class));
    }

    @Test
    void allowsEmployeeUserToRegisterEntry() throws Exception {
        UUID companyId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UserEntity employee = new UserEntity(
                UUID.randomUUID(), "Employee", "employee@monaly.com", "hashed",
                UserRole.USER, companyId
        );
        authenticate(employee);

        StockMovement movement = new StockMovement(
                UUID.randomUUID(), companyId, productId, employee.getId(),
                "entry", 6, 0, "Purchase", OffsetDateTime.now()
        );
        when(createStockMovementUseCase.create(
                org.mockito.ArgumentMatchers.argThat(request ->
                        request.type().equals("entry")
                                && request.quantity() == 6
                                && request.reason().equals("Purchase")
                                && request.productId().equals(productId)),
                eq(employee)
        )).thenReturn(movement);

        mockMvc.perform(post("/stock-movements/create")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEntryRequest(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyId").value(companyId.toString()))
                .andExpect(jsonPath("$.productId").value(productId.toString()))
                .andExpect(jsonPath("$.userId").value(employee.getId().toString()))
                .andExpect(jsonPath("$.type").value("entry"))
                .andExpect(jsonPath("$.quantity").value(6))
                .andExpect(jsonPath("$.previousBalance").value(0))
                .andExpect(jsonPath("$.reason").value("Purchase"));
    }

    @Test
    void rejectsBlankReasonBeforeCallingUseCase() throws Exception {
        UUID companyId = UUID.randomUUID();
        UserEntity employee = new UserEntity(
                UUID.randomUUID(), "Employee", "employee@monaly.com", "hashed",
                UserRole.USER, companyId
        );
        authenticate(employee);

        mockMvc.perform(post("/stock-movements/create")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEntryRequest(UUID.randomUUID()).replace("Purchase", " "))
                )
                .andExpect(status().isBadRequest());

        verify(createStockMovementUseCase, never())
                .create(any(CreateStockMovementRequest.class), any(UserEntity.class));
    }

    private void authenticate(UserEntity user) {
        when(tokenService.validateToken("test-token")).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(user);
    }

    private String validEntryRequest() {
        return validEntryRequest(UUID.randomUUID());
    }

    private String validEntryRequest(UUID productId) {
        return """
                {
                  "type": "entry",
                  "quantity": 6,
                  "reason": "Purchase",
                  "productId": "%s"
                }
                """.formatted(productId);
    }
}
