package com.monaly.erpmonaly.application.usecases.stockmovement;

import com.monaly.erpmonaly.application.DTOs.stock.CreateStockDTO;
import com.monaly.erpmonaly.application.DTOs.stock.CreateStockMovementDTO;
import com.monaly.erpmonaly.application.DTOs.stock.CreateStockMovementRequest;
import com.monaly.erpmonaly.application.gateways.products.ProductGateway;
import com.monaly.erpmonaly.application.gateways.stock.StockGateway;
import com.monaly.erpmonaly.application.gateways.stock.StockMovementGateway;
import com.monaly.erpmonaly.domain.entities.products.Product;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.domain.entities.stock.StockMovement;
import com.monaly.erpmonaly.domain.enums.UserRole;
import com.monaly.erpmonaly.infra.persistence.StockEntity;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateStockMovementUseCaseTest {
    private final UUID companyId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UserEntity user = new UserEntity(
            userId, "Employee", "employee@monaly.com", "hashed", UserRole.USER, companyId
    );

    private StockGateway stockGateway;
    private StockMovementGateway stockMovementGateway;
    private ProductGateway productGateway;
    private CreateStockMovementUseCase useCase;

    @BeforeEach
    void setUp() {
        stockGateway = mock(StockGateway.class);
        stockMovementGateway = mock(StockMovementGateway.class);
        productGateway = mock(ProductGateway.class);
        useCase = new CreateStockMovementUseCase(stockMovementGateway, stockGateway, productGateway);
        when(productGateway.findByIdAndCompany(productId, companyId)).thenReturn(product());
    }

    @Test
    void createsZeroOpeningBalanceAndRecordsMovementForAuthenticatedCompanyAndUser() throws Exception {
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        UUID stockId = UUID.randomUUID();
        when(stockGateway.findByIdAndCompanyId(productId, companyId)).thenReturn(Optional.empty());
        when(stockGateway.create(any(CreateStockDTO.class))).thenAnswer(invocation -> {
            CreateStockDTO request = invocation.getArgument(0);
            assertEquals(companyId, request.companyId());
            assertEquals(productId, request.productId());
            assertEquals(0, request.quantity());
            assertEquals(4, request.minimumQuantity());
            return new Stock(stockId, request.companyId(), request.productId(), request.quantity(),
                    request.minimumQuantity(), createdAt, createdAt, null);
        });
        when(stockMovementGateway.create(any(CreateStockMovementDTO.class))).thenAnswer(invocation -> {
            CreateStockMovementDTO request = invocation.getArgument(0);
            return new StockMovement(UUID.randomUUID(), request.companyId(), request.productId(), request.userId(),
                    request.type(), request.quantity(), request.previousBalance(), request.reason(),
                    request.createdAt());
        });

        StockMovement result = useCase.create(request("entry", 6, 4, "Initial receipt"), user);

        assertEquals(companyId, result.getCompanyId());
        assertEquals(productId, result.getProductId());
        assertEquals(userId, result.getUserId());
        assertEquals("entry", result.getType());
        assertEquals(6, result.getQuantity());
        assertEquals(0, result.getPreviousBalance());
        assertEquals("Initial receipt", result.getReason());
        assertNotNull(result.getId());

        verify(stockGateway).update(any(StockEntity.class));
        verify(stockMovementGateway).create(any(CreateStockMovementDTO.class));
    }

    @Test
    void createsStockWhenMinimumQuantityIsNotConfigured() {
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        when(stockGateway.findByIdAndCompanyId(productId, companyId)).thenReturn(Optional.empty());
        when(stockGateway.create(any(CreateStockDTO.class))).thenAnswer(invocation -> {
            CreateStockDTO request = invocation.getArgument(0);
            return new Stock(
                    UUID.randomUUID(), request.companyId(), request.productId(), request.quantity(),
                    request.minimumQuantity(), createdAt, createdAt, null
            );
        });

        assertDoesNotThrow(() -> useCase.create(request("entry", 1, null, "First receipt"), user));
    }

    @Test
    void increasesExistingBalanceWhenEmployeeRegistersEntry() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        Stock existingStock = new Stock(UUID.randomUUID(), companyId, productId, 9, 0, now, now, null);
        when(stockGateway.findByIdAndCompanyId(productId, companyId)).thenReturn(Optional.of(existingStock));

        useCase.create(request("entry", 6, "Purchase"), user);

        verify(stockGateway, never()).create(any(CreateStockDTO.class));
        verify(stockGateway).update(org.mockito.ArgumentMatchers.argThat(
                entity -> entity.getQuantity() == 15 && entity.getCompanyId().equals(companyId)
                        && entity.getProductId().equals(productId)
        ));
        verify(stockMovementGateway).create(org.mockito.ArgumentMatchers.argThat(
                movement -> movement.companyId().equals(companyId)
                        && movement.productId().equals(productId)
                        && movement.userId().equals(userId)
                        && movement.type().equals("entry")
                        && movement.quantity() == 6
                        && movement.previousBalance() == 9
                        && movement.reason().equals("Purchase")
        ));
    }

    @Test
    void updatesExistingBalanceAndAppendsMovement() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        Stock existingStock = new Stock(UUID.randomUUID(), companyId, productId, 9, 0, now, now, null);
        when(stockGateway.findByIdAndCompanyId(productId, companyId)).thenReturn(Optional.of(existingStock));

        useCase.create(request("exit", 4, "Damaged goods"), user);

        verify(stockGateway, never()).create(any(CreateStockDTO.class));
        verify(stockGateway).update(org.mockito.ArgumentMatchers.argThat(
                entity -> entity.getQuantity() == 5 && entity.getCompanyId().equals(companyId)
                        && entity.getProductId().equals(productId)
        ));
        verify(stockMovementGateway).create(org.mockito.ArgumentMatchers.argThat(
                movement -> movement.companyId().equals(companyId)
                        && movement.productId().equals(productId)
                        && movement.userId().equals(userId)
                        && movement.type().equals("exit")
                        && movement.quantity() == 4
                        && movement.previousBalance() == 9
                        && movement.reason().equals("Damaged goods")
                        && movement.createdAt() != null
        ));
    }

    @Test
    void recordsBalanceBeforeAdjustment() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        Stock existingStock = new Stock(UUID.randomUUID(), companyId, productId, 9, 0, now, now, null);
        when(stockGateway.findByIdAndCompanyId(productId, companyId)).thenReturn(Optional.of(existingStock));

        useCase.create(request("adjustment", 4, "Inventory count"), user);

        verify(stockGateway).update(org.mockito.ArgumentMatchers.argThat(
                entity -> entity.getQuantity() == 4
                        && entity.getCompanyId().equals(companyId)
                        && entity.getProductId().equals(productId)
        ));
        verify(stockMovementGateway).create(org.mockito.ArgumentMatchers.argThat(
                movement -> movement.type().equals("adjustment")
                        && movement.quantity() == 4
                        && movement.previousBalance() == 9
                        && movement.reason().equals("Inventory count")
        ));
    }

    @Test
    void rejectsProductNotBelongingToAuthenticatedCompanyWithoutChangingStock() {
        when(productGateway.findByIdAndCompany(productId, companyId)).thenReturn(null);

        assertThrows(EntityNotFoundException.class, () -> useCase.create(request("entry", 1, "Receipt"), user));

        verify(stockGateway, never()).findByIdAndCompanyId(any(), any());
        verify(stockGateway, never()).create(any(CreateStockDTO.class));
        verify(stockGateway, never()).update(any(StockEntity.class));
        verify(stockMovementGateway, never()).create(any(CreateStockMovementDTO.class));
    }

    @Test
    void rejectsExitBeyondBalanceWithoutUpdatingStockOrRecordingMovement() {
        OffsetDateTime now = OffsetDateTime.now();
        when(stockGateway.findByIdAndCompanyId(productId, companyId))
                .thenReturn(Optional.of(new Stock(UUID.randomUUID(), companyId, productId, 2, 0, now, now, null)));

        assertThrows(IllegalStateException.class, () -> useCase.create(request("exit", 3, "Sale"), user));

        verify(stockGateway, never()).update(any(StockEntity.class));
        verify(stockMovementGateway, never()).create(any(CreateStockMovementDTO.class));
    }

    @Test
    void marksAllExceptionsForRollback() throws NoSuchMethodException {
        Transactional transactional = CreateStockMovementUseCase.class
                .getMethod("create", CreateStockMovementRequest.class, UserEntity.class)
                .getAnnotation(Transactional.class);

        assertNotNull(transactional);
        assertEquals(Exception.class, transactional.rollbackFor()[0]);
    }

    private CreateStockMovementRequest request(String type, int quantity, String reason) {
        return request(type, quantity, 0, reason);
    }

    private CreateStockMovementRequest request(
            String type,
            int quantity,
            Integer minimumQuantity,
            String reason
    ) {
        return new CreateStockMovementRequest(type, quantity, minimumQuantity, reason, productId);
    }

    private Product product() {
        OffsetDateTime now = OffsetDateTime.now();
        return new Product(productId, companyId, "Product", "SKU-1", BigDecimal.TEN, "Description",
                "ACTIVE", now, now, null);
    }
}
