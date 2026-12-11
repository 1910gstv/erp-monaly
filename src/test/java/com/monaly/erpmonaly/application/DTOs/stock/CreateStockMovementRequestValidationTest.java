package com.monaly.erpmonaly.application.DTOs.stock;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateStockMovementRequestValidationTest {
    private static Validator validator;
    private static AutoCloseable validatorFactory;

    @BeforeAll
    static void setUpValidator() {
        var factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        validatorFactory = factory::close;
    }

    @AfterAll
    static void closeValidator() throws Exception {
        validatorFactory.close();
    }

    @Test
    void acceptsPositiveEntryAndExitAndZeroAdjustment() {
        assertValid(request("entry", 1, "Purchase"));
        assertValid(request("exit", 1, "Sale"));
        assertValid(request("adjustment", 0, "Inventory count"));
    }

    @Test
    void acceptsMissingZeroAndPositiveMinimumQuantity() {
        assertValid(request("entry", 1, null, "Purchase"));
        assertValid(request("entry", 1, 0, "Purchase"));
        assertValid(request("entry", 1, 5, "Purchase"));
    }

    @Test
    void rejectsNegativeMinimumQuantity() {
        assertHasViolation(request("entry", 1, -1, "Purchase"), "minimumQuantity");
    }

    @Test
    void rejectsMissingOrUnsupportedType() {
        assertHasViolation(request(null, 1, "Reason"), "type");
        assertHasViolation(request("unknown", 1, "Reason"), "type");
    }

    @Test
    void rejectsZeroEntryOrExitAndNegativeAdjustment() {
        assertInvalid(request("entry", 0, "Reason"));
        assertInvalid(request("exit", 0, "Reason"));
        assertInvalid(request("adjustment", -1, "Reason"));
    }

    @Test
    void rejectsMissingQuantityReasonAndProduct() {
        assertHasViolation(new CreateStockMovementRequest("entry", null, null, "Reason", UUID.randomUUID()), "quantity");
        assertHasViolation(request("entry", 1, " "), "reason");
        assertHasViolation(new CreateStockMovementRequest("entry", 1, null, "Reason", null), "productId");
    }

    private static CreateStockMovementRequest request(String type, Integer quantity, String reason) {
        return request(type, quantity, null, reason);
    }

    private static CreateStockMovementRequest request(
            String type,
            Integer quantity,
            Integer minimumQuantity,
            String reason
    ) {
        return new CreateStockMovementRequest(type, quantity, minimumQuantity, reason, UUID.randomUUID());
    }

    private static void assertValid(CreateStockMovementRequest request) {
        assertTrue(validator.validate(request).isEmpty());
    }

    private static void assertInvalid(CreateStockMovementRequest request) {
        assertFalse(validator.validate(request).isEmpty());
    }

    private static void assertHasViolation(CreateStockMovementRequest request, String field) {
        assertFalse(validator.validate(request).stream().noneMatch(violation ->
                violation.getPropertyPath().toString().equals(field)));
    }
}
