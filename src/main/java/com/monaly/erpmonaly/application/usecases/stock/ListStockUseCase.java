package com.monaly.erpmonaly.application.usecases.stock;

import com.monaly.erpmonaly.application.DTOs.stock.ListProductByIdFilter;
import com.monaly.erpmonaly.application.DTOs.stock.StockWithMovementResponseDTO;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.monaly.erpmonaly.application.gateways.stock.StockGateway;
import com.monaly.erpmonaly.application.gateways.stock.StockMovementGateway;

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
    public Page<Stock> listAll(UserEntity userEntity,
                               int page,
                               int size
    ) {
        UUID companyId = userEntity.getCompanyId();

        Pageable pageable = PageRequest.of(page, size, Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id"))
        );

        return stockGateway.findAllByCompanyId(companyId, pageable);
    }

    // Listar estoque de um produto com - tabela stock + stock_movements
    // Filtrar por período e tipo
    public Page<StockWithMovementResponseDTO> listByProductId(UserEntity userEntity, UUID productId, ListProductByIdFilter filters) {
        UUID companyId = userEntity.getCompanyId();

        stockGateway.findByIdAndCompanyId(productId, companyId);
        // stockMovementGateway
        return new StockWithMovementResponseDTO();
    }


}
