package com.monaly.erpmonaly.api.controllers.stock;

import com.monaly.erpmonaly.application.usecases.stock.ListStockUseCase;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("stock")
public class StockController {
    private final ListStockUseCase listStockUseCase;

    public StockController(ListStockUseCase listStockUseCase) {
        this.listStockUseCase = listStockUseCase;
    }

    @GetMapping("/list")
    public Page<Stock> listById(@AuthenticationPrincipal UserEntity userEntity){
        int page = 0;
        int size = 10;
        return listStockUseCase.listAll(userEntity, page, size);
    }

}
