package com.monaly.erpmonaly.api.controllers.stock;

import com.monaly.erpmonaly.application.DTOs.stock.ListProductByIdFilter;
import com.monaly.erpmonaly.application.DTOs.stock.StockWithMovementResponseDTO;
import com.monaly.erpmonaly.application.usecases.stock.ListStockUseCase;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.domain.enums.UserRole;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import com.monaly.erpmonaly.infra.persistence.UserRepository;
import com.monaly.erpmonaly.infra.security.SecurityConfig;
import com.monaly.erpmonaly.infra.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StockController.class)
@Import(SecurityConfig.class)
class StockControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListStockUseCase listStockUseCase;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void rejectsUnauthenticatedStockList() throws Exception {
        mockMvc.perform(get("/stock/list"))
                .andExpect(status().isUnauthorized());

        verify(listStockUseCase, never()).listAll(
                org.mockito.ArgumentMatchers.any(UserEntity.class),
                org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt()
        );
    }

    @Test
    void listsCompanyStockWithRequestedPageForAuthenticatedEmployee() throws Exception {
        UserEntity employee = authenticatedEmployee();
        authenticate(employee);

        mockMvc.perform(get("/stock/list")
                        .header("Authorization", "Bearer test-token")
                        .param("page", "2")
                        .param("size", "5"))
                .andExpect(status().isOk());

        verify(listStockUseCase).listAll(employee, 2, 5);
    }

    @Test
    void returnsMovementDetailsAndPassesDateAndTypeFilters() throws Exception {
        UserEntity employee = authenticatedEmployee();
        UUID productId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-15T12:30:00Z");
        authenticate(employee);

        StockWithMovementResponseDTO response = new StockWithMovementResponseDTO(
                5,
                "Estoque no limite",
                List.of(new StockWithMovementResponseDTO.MovementItem(
                        "adjustment", 5, 7, "Physical count", createdAt
                ))
        );
        LocalDate initialDate = LocalDate.of(2026, 1, 1);
        LocalDate finalDate = LocalDate.of(2026, 1, 31);
        OffsetDateTime expectedInitialDate = initialDate.atStartOfDay().atOffset(ZoneOffset.of("-03:00"));
        OffsetDateTime expectedFinalDate = finalDate.plusDays(1).atStartOfDay()
                .atOffset(ZoneOffset.of("-03:00")).minusNanos(1);
        ListProductByIdFilter expectedFilter = new ListProductByIdFilter(
                "adjustment", expectedInitialDate, expectedFinalDate, 1, 2
        );
        when(listStockUseCase.listByProductId(eq(employee), eq(productId), eq(expectedFilter)))
                .thenReturn(response);

        mockMvc.perform(get("/stock/list/{id}", productId)
                        .header("Authorization", "Bearer test-token")
                        .param("type", "adjustment")
                        .param("initialDate", "2026-01-01")
                        .param("finalDate", "2026-01-31")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(5))
                .andExpect(jsonPath("$.stockLevelStatus").value("Estoque no limite"))
                .andExpect(jsonPath("$.movements[0].type").value("adjustment"))
                .andExpect(jsonPath("$.movements[0].quantity").value(5))
                .andExpect(jsonPath("$.movements[0].previousBalance").value(7))
                .andExpect(jsonPath("$.movements[0].reason").value("Physical count"))
                .andExpect(jsonPath("$.movements[0].createdAt").isNotEmpty());

        verify(listStockUseCase).listByProductId(employee, productId, expectedFilter);
    }

    private void authenticate(UserEntity user) {
        when(tokenService.validateToken("test-token")).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(user);
    }

    private UserEntity authenticatedEmployee() {
        return new UserEntity(
                UUID.randomUUID(), "Employee", "employee@monaly.com", "hashed",
                UserRole.USER, UUID.randomUUID()
        );
    }
}
