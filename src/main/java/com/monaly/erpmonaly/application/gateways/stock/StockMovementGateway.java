package com.monaly.erpmonaly.application.gateways.stock;

import com.monaly.erpmonaly.application.DTOs.stock.CreateStockMovementDTO;
import com.monaly.erpmonaly.application.DTOs.stock.CreateStockMovementRequest;
import com.monaly.erpmonaly.domain.entities.stock.StockMovement;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface StockMovementGateway {
    StockMovement create(CreateStockMovementDTO request);
    Page<StockMovement> listByProductIdAndCompanyIdPageable(UUID productId, UUID companyId, Pageable pageable, String type, OffsetDateTime initialDate, OffsetDateTime finalDate);
}
