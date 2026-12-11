package com.monaly.erpmonaly.application.usecases.stock;

import com.monaly.erpmonaly.application.DTOs.stock.ListAllStockRequestDTO;
import com.monaly.erpmonaly.application.DTOs.stock.ListProductByIdFilter;
import com.monaly.erpmonaly.application.DTOs.stock.StockWithMovementResponseDTO;
import com.monaly.erpmonaly.application.gateways.stock.StockGateway;
import com.monaly.erpmonaly.application.gateways.stock.StockMovementGateway;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.domain.entities.stock.StockMovement;
import com.monaly.erpmonaly.domain.enums.StockLevelStatus;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListStockUseCase {
    private final StockGateway stockGateway;
    private final StockMovementGateway stockMovementGateway;

    public ListStockUseCase(StockGateway stockGateway, StockMovementGateway stockMovementGateway) {
        this.stockGateway = stockGateway;
        this.stockMovementGateway = stockMovementGateway;
    }


    // Listar todos os estoques da empresa - tabela stock
    public Page<ListAllStockRequestDTO> listAll(UserEntity userEntity,
                                                int page,
                                                int size
    ) {
        UUID companyId = userEntity.getCompanyId();

        Pageable pageable = PageRequest.of(page, size, Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id"))
        );

        return stockGateway.findAllByCompanyId(companyId, pageable).map(stock -> new ListAllStockRequestDTO(
                stock.getId(),
                stock.getCompanyId(),
                stock.getProductId(),
                stock.getQuantity(),
                StockLevelStatus.fromQuantity(stock.getQuantity(), stock.getMinimumQuantity()).getDescription(),
                stock.getCreatedAt(),
                stock.getUpdatedAt(),
                stock.getDeletedAt()
        ));


    }

    public StockWithMovementResponseDTO listByProductId(UserEntity userEntity, UUID productId, ListProductByIdFilter filters) {
        UUID companyId = userEntity.getCompanyId();

        Stock stock = stockGateway.findByIdAndCompanyId(productId, companyId)
                .orElseThrow(() -> new EntityNotFoundException("Estoque não encontrado para o produto informado"));
        Pageable pageable = PageRequest.of(filters.page(), filters.size(), Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id"))
        );
        // stockMovementGateway
        Page<StockMovement> stockMovementPage = stockMovementGateway.listByProductIdAndCompanyIdPageable(
                productId,
                companyId,
                pageable,
                filters.type(),
                filters.initialDate(),
                filters.finalDate()
        );

        List<StockWithMovementResponseDTO.MovementItem> movements = stockMovementPage.getContent()
                .stream()
                .map(movement -> new StockWithMovementResponseDTO.MovementItem(
                        movement.getType(), // ou movement.getType() se já for String
                        movement.getQuantity(),
                        movement.getPreviousBalance(),
                        movement.getReason(),
                        movement.getCreatedAt()
                ))
                .toList();

        var stockLevelStatus = StockLevelStatus.fromQuantity(stock.getQuantity(), stock.getMinimumQuantity());

        return new StockWithMovementResponseDTO(
                stock.getQuantity(),
                stockLevelStatus.getDescription(),
                movements
        );
    }

}
