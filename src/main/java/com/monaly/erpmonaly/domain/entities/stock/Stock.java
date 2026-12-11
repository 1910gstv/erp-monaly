package com.monaly.erpmonaly.domain.entities.stock;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public final class Stock {
    private UUID id;
    private UUID companyId;
    private final UUID productId;
    private int quantity;
    private Integer minimumQuantity;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime deletedAt;

    public Stock(UUID id, UUID companyId, UUID productId, int quantity, Integer minimumQuantity, OffsetDateTime createdAt, OffsetDateTime updatedAt, OffsetDateTime deletedAt) {
        this.id = id;
        this.companyId = companyId;
        this.productId = productId;
        this.quantity = quantity;
        this.minimumQuantity = minimumQuantity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public void setCompanyId(UUID companyId) {
        this.companyId = companyId;
    }

    public UUID getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Integer getMinimumQuantity() {
        return minimumQuantity;
    }

    public void setMinimumQuantity(Integer minimumQuantity) {
        this.minimumQuantity = minimumQuantity;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public OffsetDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(OffsetDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void calculateNewStock(String type, int receivedQuantity) {
        if (type == null) {
            throw new IllegalArgumentException("Tipo de movimentação é obrigatório");
        }

        switch (type) {
            case "entry" -> {
                if (receivedQuantity <= 0) {
                    throw new IllegalArgumentException("Quantidade de entrada deve ser maior que zero");
                }
                this.quantity += receivedQuantity;
            }
            case "exit" -> {
                if (receivedQuantity <= 0) {
                    throw new IllegalArgumentException("Quantidade de saída deve ser maior que zero");
                }
                if (receivedQuantity > this.quantity) {
                    throw new IllegalStateException("Não é possível retirar mais produto do que tem no estoque");
                }
                this.quantity -= receivedQuantity;
            }
            case "adjustment" -> {
                if (receivedQuantity < 0) {
                    throw new IllegalArgumentException("Quantidade de ajuste não pode ser negativa");
                }
                this.quantity = receivedQuantity;
            }
            default -> throw new IllegalArgumentException("Tipo de movimentação inválido: " + type);
        }

        this.updatedAt = OffsetDateTime.now();
    }

    ;
}
