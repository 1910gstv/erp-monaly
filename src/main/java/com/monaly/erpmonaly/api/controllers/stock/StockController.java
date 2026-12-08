package com.monaly.erpmonaly.api.controllers.stock;

import com.monaly.erpmonaly.application.DTOs.stock.ListProductByIdFilter;
import com.monaly.erpmonaly.application.DTOs.stock.StockWithMovementResponseDTO;
import com.monaly.erpmonaly.application.usecases.stock.ListStockUseCase;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("stock")
public class StockController {
    private final ListStockUseCase listStockUseCase;

    public StockController(ListStockUseCase listStockUseCase) {
        this.listStockUseCase = listStockUseCase;
    }

    @GetMapping("/list")
    public Page<Stock> listByCompanyId(@AuthenticationPrincipal UserEntity userEntity) {
        int page = 0;
        int size = 10;
        return listStockUseCase.listAll(userEntity, page, size);
    }

    @GetMapping("/list/{id}")
    public Page<StockWithMovementResponseDTO> listStockByProductId(
            @AuthenticationPrincipal UserEntity userEntity,
            @PathVariable UUID id,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) OffsetDateTime initialDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) OffsetDateTime finalDate,
            @RequestParam int page,
            @RequestParam int size
    ) {

        var filter = new ListProductByIdFilter(type, initialDate, finalDate, page, size);

        return listStockUseCase.listByProductId(userEntity, id, filter);
    }


}
