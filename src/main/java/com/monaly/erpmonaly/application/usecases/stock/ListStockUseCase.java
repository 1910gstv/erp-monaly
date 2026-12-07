package com.monaly.erpmonaly.application.usecases.stock;

import org.springframework.stereotype.Service;

import com.monaly.erpmonaly.application.gateways.stock.StockGateway;
import com.monaly.erpmonaly.application.gateways.stock.StockMovementGateway;

@Service
public class ListStockUseCase {
    private final StockGateway stockGateway;
    private final StockMovementGateway stockMovementGateway;

    public ListStockUseCase() {
        this.stockGateway = null;
        this.stockMovementGateway = null;
    }

    // Listar todos os estoques da empresa - tabela stock

    // Listar estoque de um produto com - tabela stock + stock_movements
        // Filtrar por período e tipo


    
}
