package com.monaly.erpmonaly.application.gateways.stock;

import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.infra.persistence.StockEntity;

public class StockEntityMapper {
    public Stock toDomain(StockEntity entity){
        return new Stock(
                entity.getId(),
                entity.getCompanyId(),
                entity.getProductId(),
                entity.getQuantity(),
                entity.getMinimumQuantity(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    }
}