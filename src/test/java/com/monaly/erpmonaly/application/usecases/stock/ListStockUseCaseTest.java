package com.monaly.erpmonaly.application.usecases.stock;

import com.monaly.erpmonaly.application.DTOs.stock.ListAllStockRequestDTO;
import com.monaly.erpmonaly.application.DTOs.stock.ListProductByIdFilter;
import com.monaly.erpmonaly.application.gateways.stock.StockGateway;
import com.monaly.erpmonaly.application.gateways.stock.StockMovementGateway;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.domain.entities.stock.StockMovement;
import com.monaly.erpmonaly.domain.enums.UserRole;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListStockUseCaseTest {
    private final UUID companyId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UserEntity user = new UserEntity(
            userId, "Employee", "employee@monaly.com", "hashed", UserRole.USER, companyId
    );

    private StockGateway stockGateway;
    private StockMovementGateway stockMovementGateway;
    private ListStockUseCase useCase;

    @BeforeEach
    void setUp() {
        stockGateway = mock(StockGateway.class);
        stockMovementGateway = mock(StockMovementGateway.class);
        useCase = new ListStockUseCase(stockGateway, stockMovementGateway);
    }

    @Test
    void listsOnlyAuthenticatedCompanyStockWithRequestedPagination() {
        OffsetDateTime now = OffsetDateTime.now();
        Stock stock = new Stock(UUID.randomUUID(), companyId, productId, 5, 5, now, now, null);
        when(stockGateway.findAllByCompanyId(eq(companyId), argThat(pageable ->
                pageable.getPageNumber() == 1
                        && pageable.getPageSize() == 2
                        && pageable.getSort().equals(Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                ))
        ))).thenReturn(new PageImpl<>(List.of(stock), PageRequest.of(1, 2), 3));

        Page<ListAllStockRequestDTO> result = useCase.listAll(user, 1, 2);

        assertEquals(3, result.getTotalElements());
        assertEquals(1, result.getNumber());
        assertEquals(companyId, result.getContent().get(0).companyId());
        assertEquals(productId, result.getContent().get(0).productId());
        assertEquals(5, result.getContent().get(0).quantity());
        assertEquals("Estoque no limite", result.getContent().get(0).stockLevelStatus());
        verify(stockGateway).findAllByCompanyId(eq(companyId), argThat(pageable ->
                pageable.getPageNumber() == 1 && pageable.getPageSize() == 2
        ));
    }

    @Test
    void returnsProductBalanceAndMovementDetailsScopedToAuthenticatedCompany() {
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-10T12:30:00Z");
        OffsetDateTime initialDate = OffsetDateTime.parse("2026-01-01T00:00:00-03:00");
        OffsetDateTime finalDate = OffsetDateTime.parse("2026-01-31T23:59:59.999999999-03:00");
        Stock stock = new Stock(
                UUID.randomUUID(), companyId, productId, 5, 5, createdAt, createdAt, null
        );
        StockMovement adjustment = new StockMovement(
                UUID.randomUUID(), companyId, productId, userId,
                "adjustment", 5, 7, "Physical count", createdAt
        );
        ListProductByIdFilter filters = new ListProductByIdFilter(
                "adjustment", initialDate, finalDate, 1, 2
        );
        when(stockGateway.findByIdAndCompanyId(productId, companyId)).thenReturn(Optional.of(stock));
        when(stockMovementGateway.listByProductIdAndCompanyIdPageable(
                eq(productId),
                eq(companyId),
                argThat(pageable -> pageable.getPageNumber() == 1
                        && pageable.getPageSize() == 2
                        && pageable.getSort().equals(Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                ))),
                eq("adjustment"),
                eq(initialDate),
                eq(finalDate)
        )).thenReturn(new PageImpl<>(
                List.of(adjustment),
                PageRequest.of(1, 2),
                3
        ));

        var result = useCase.listByProductId(user, productId, filters);

        assertEquals(5, result.balance());
        assertEquals("Estoque no limite", result.stockLevelStatus());
        assertEquals(1, result.movements().size());
        assertEquals("adjustment", result.movements().get(0).type());
        assertEquals(5, result.movements().get(0).quantity());
        assertEquals(7, result.movements().get(0).previousBalance());
        assertEquals("Physical count", result.movements().get(0).reason());
        assertEquals(createdAt, result.movements().get(0).createdAt());
        verify(stockGateway).findByIdAndCompanyId(productId, companyId);
        verify(stockMovementGateway).listByProductIdAndCompanyIdPageable(
                eq(productId),
                eq(companyId),
                argThat(pageable -> pageable.getPageNumber() == 1 && pageable.getPageSize() == 2),
                eq("adjustment"),
                eq(initialDate),
                eq(finalDate)
        );
    }

    @Test
    void doesNotQueryMovementsWhenProductHasNoStockInAuthenticatedCompany() {
        when(stockGateway.findByIdAndCompanyId(productId, companyId)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> useCase.listByProductId(
                        user,
                        productId,
                        new ListProductByIdFilter(null, null, null, 0, 10)
                )
        );

        verify(stockMovementGateway, never()).listByProductIdAndCompanyIdPageable(
                eq(productId), eq(companyId), org.mockito.ArgumentMatchers.any(),
                eq(null), eq(null), eq(null)
        );
    }
}
