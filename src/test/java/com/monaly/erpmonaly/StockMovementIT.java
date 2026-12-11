package com.monaly.erpmonaly;

import com.monaly.erpmonaly.application.DTOs.stock.CreateStockMovementRequest;
import com.monaly.erpmonaly.application.usecases.stockmovement.CreateStockMovementUseCase;
import com.monaly.erpmonaly.domain.enums.UserRole;
import com.monaly.erpmonaly.infra.persistence.CompanyEntity;
import com.monaly.erpmonaly.infra.persistence.CompanyRepository;
import com.monaly.erpmonaly.infra.persistence.ProductEntity;
import com.monaly.erpmonaly.infra.persistence.ProductRepository;
import com.monaly.erpmonaly.infra.persistence.StockEntity;
import com.monaly.erpmonaly.infra.persistence.StockMovementEntity;
import com.monaly.erpmonaly.infra.persistence.StockMovementRepository;
import com.monaly.erpmonaly.infra.persistence.StockRepository;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import com.monaly.erpmonaly.infra.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
class StockMovementIT {
    @Container
    private static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:17-alpine")
                    .withStartupTimeout(Duration.ofMinutes(3));

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private CreateStockMovementUseCase createStockMovementUseCase;

    private UserEntity user;
    private UUID companyId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        stockMovementRepository.deleteAllInBatch();
        stockRepository.deleteAllInBatch();
        productRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();
        companyRepository.deleteAllInBatch();

        OffsetDateTime now = OffsetDateTime.now();
        companyId = UUID.randomUUID();
        companyRepository.saveAndFlush(new CompanyEntity(companyId, "Stock Company", taxId(), now, now));

        user = userRepository.saveAndFlush(new UserEntity(
                UUID.randomUUID(), "Stock Admin", UUID.randomUUID() + "@monaly.com",
                "hashed", UserRole.ADMIN, companyId
        ));

        productId = UUID.randomUUID();
        productRepository.saveAndFlush(new ProductEntity(
                productId, companyId, "Stock Product", "STOCK-1", BigDecimal.TEN,
                "Description", "ACTIVE", now, now, null
        ));
    }

    @Test
    @Transactional
    void persistsBalanceAndAppendsMovementHistoryForEachOperation() throws Exception {
        createStockMovementUseCase.create(request("entry", 10, "Initial receipt"), user);
        createStockMovementUseCase.create(request("exit", 3, "Customer sale"), user);
        createStockMovementUseCase.create(request("adjustment", 0, "Inventory count"), user);

        var savedStock = stockRepository.findByProductIdAndCompanyId(productId, companyId).orElseThrow();
        List<StockMovementEntity> movements = stockMovementRepository.findAll();

        assertEquals(0, savedStock.getQuantity());
        assertEquals(3, movements.size());
        assertTrue(movements.stream().anyMatch(movement -> hasFields(
                movement, "entry", 10, 0, "Initial receipt"
        )));
        assertTrue(movements.stream().anyMatch(movement -> hasFields(
                movement, "exit", 3, 10, "Customer sale"
        )));
        assertTrue(movements.stream().anyMatch(movement -> hasFields(
                movement, "adjustment", 0, 7, "Inventory count"
        )));
        movements.forEach(movement -> {
            assertNotNull(movement.getId());
            assertEquals(companyId, movement.getCompanyId());
            assertEquals(productId, movement.getProductId());
            assertEquals(user.getId(), movement.getUserId());
            assertNotNull(movement.getCreatedAt());
        });
    }

    @Test
    void concurrentExitsCannotConsumeMoreThanAvailableStock() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        UUID stockId = UUID.randomUUID();
        stockRepository.saveAndFlush(new StockEntity(
                stockId, companyId, productId, 1, 0, now, now, null
        ));

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<?> firstExit = submitConcurrentExit(executor, ready, start);
            Future<?> secondExit = submitConcurrentExit(executor, ready, start);

            assertTrue(ready.await(5, TimeUnit.SECONDS), "Both exit requests should be ready");
            start.countDown();

            int successfulExits = 0;
            int rejectedExits = 0;
            for (Future<?> exit : List.of(firstExit, secondExit)) {
                try {
                    exit.get(10, TimeUnit.SECONDS);
                    successfulExits++;
                } catch (ExecutionException exception) {
                    if (exception.getCause() instanceof IllegalStateException) {
                        rejectedExits++;
                    } else {
                        throw exception;
                    }
                }
            }

            assertEquals(1, successfulExits);
            assertEquals(1, rejectedExits);
            assertEquals(0, stockRepository.findById(stockId).orElseThrow().getQuantity());
            assertEquals(1, stockMovementRepository.count());
            assertEquals(1, stockMovementRepository.findAll().get(0).getPreviousBalance());
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void filtersAndPaginatesMovementsByCompanyTypeAndInclusiveDateRange() {
        OffsetDateTime start = OffsetDateTime.parse("2026-01-10T00:00:00Z");
        OffsetDateTime beforeStart = start.minusDays(1);
        OffsetDateTime withinRange = start.plusDays(1);
        OffsetDateTime end = start.plusDays(2);
        OffsetDateTime afterEnd = start.plusDays(3);

        UUID otherCompanyId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        companyRepository.saveAndFlush(new CompanyEntity(
                otherCompanyId, "Other Stock Company", taxId(), now, now
        ));

        StockMovementEntity entryAtStart = movement(companyId, "entry", 5, start);
        StockMovementEntity exitWithinRange = movement(companyId, "exit", 2, withinRange);
        StockMovementEntity entryAtEnd = movement(companyId, "entry", 4, end);
        StockMovementEntity entryBeforeStart = movement(companyId, "entry", 3, beforeStart);
        StockMovementEntity entryAfterEnd = movement(companyId, "entry", 6, afterEnd);
        StockMovementEntity entryForOtherCompany = movement(otherCompanyId, "entry", 7, withinRange);
        stockMovementRepository.saveAllAndFlush(List.of(
                entryAtStart,
                exitWithinRange,
                entryAtEnd,
                entryBeforeStart,
                entryAfterEnd,
                entryForOtherCompany
        ));

        Page<StockMovementEntity> result = stockMovementRepository.findPageByProductIdAndCompanyId(
                productId,
                companyId,
                PageRequest.of(0, 1, Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )),
                "entry",
                start,
                end
        );

        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getNumberOfElements());
        assertEquals(entryAtEnd.getId(), result.getContent().get(0).getId());

        Page<StockMovementEntity> unfilteredResult = stockMovementRepository.findPageByProductIdAndCompanyId(
                productId,
                companyId,
                PageRequest.of(0, 10),
                null,
                null,
                null
        );

        assertEquals(5, unfilteredResult.getTotalElements());
    }

    @Test
    void rollsBackBalanceWhenMovementCannotBePersisted() {
        CreateStockMovementRequest request = new CreateStockMovementRequest(
                "entry", 5, 0, null, productId
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> createStockMovementUseCase.create(request, user)
        );

        assertEquals(0, stockRepository.count());
        assertEquals(0, stockMovementRepository.count());
    }

    @Test
    void databaseRejectsUnsupportedTypesAndInvalidQuantities() {
        assertDatabaseRejectsMovement("unknown", 1);
        assertDatabaseRejectsMovement("entry", 0);
        assertDatabaseRejectsMovement("exit", 0);
        assertDatabaseRejectsMovement("adjustment", -1);
    }

    @Test
    void databaseAllowsMissingMinimumAndEntityPreservesIt() {
        OffsetDateTime now = OffsetDateTime.now();
        UUID stockId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO stock (id, company_id, product_id, quantity, minimum_quantity, created_at, updated_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                stockId, companyId, productId, 0, null, now, now
        );

        assertNull(
                stockRepository.findByProductIdAndCompanyId(productId, companyId)
                        .orElseThrow()
                        .getMinimumQuantity()
        );
    }

    @Test
    void databaseRejectsNegativeMinimumQuantity() {
        OffsetDateTime now = OffsetDateTime.now();

        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO stock (id, company_id, product_id, quantity, minimum_quantity, created_at, updated_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), companyId, productId, 0, -1, now, now
        ));
    }

    private void assertDatabaseRejectsMovement(String type, int quantity) {
        StockMovementEntity movement = new StockMovementEntity(
                UUID.randomUUID(), companyId, productId, user.getId(), type, quantity, 0,
                "Validation", OffsetDateTime.now()
        );

        assertThrows(DataIntegrityViolationException.class, () -> stockMovementRepository.saveAndFlush(movement));
    }

    private boolean hasFields(
            StockMovementEntity movement,
            String type,
            int quantity,
            int previousBalance,
            String reason
    ) {
        return type.equals(movement.getType())
                && quantity == movement.getQuantity()
                && previousBalance == movement.getPreviousBalance()
                && reason.equals(movement.getReason());
    }

    private StockMovementEntity movement(
            UUID movementCompanyId,
            String type,
            int quantity,
            OffsetDateTime createdAt
    ) {
        return new StockMovementEntity(
                UUID.randomUUID(),
                movementCompanyId,
                productId,
                user.getId(),
                type,
                quantity,
                0,
                "Test movement",
                createdAt
        );
    }

    private CreateStockMovementRequest request(String type, int quantity, String reason) {
        return new CreateStockMovementRequest(type, quantity, 0, reason, productId);
    }

    private Future<?> submitConcurrentExit(
            ExecutorService executor,
            CountDownLatch ready,
            CountDownLatch start
    ) {
        return executor.submit(() -> {
            ready.countDown();
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting to start concurrent exit");
            }
            return createStockMovementUseCase.create(request("exit", 1, "Concurrent sale"), user);
        });
    }

    private String taxId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 14);
    }
}
