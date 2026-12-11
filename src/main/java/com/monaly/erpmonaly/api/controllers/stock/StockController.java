package com.monaly.erpmonaly.api.controllers.stock;

import com.monaly.erpmonaly.application.DTOs.stock.ListAllStockRequestDTO;
import com.monaly.erpmonaly.application.DTOs.stock.ListProductByIdFilter;
import com.monaly.erpmonaly.application.DTOs.stock.StockWithMovementResponseDTO;
import com.monaly.erpmonaly.application.usecases.stock.ListStockUseCase;
import com.monaly.erpmonaly.domain.entities.stock.Stock;
import com.monaly.erpmonaly.infra.persistence.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;

@RestController
@RequestMapping("stock")
public class StockController {
    private final ListStockUseCase listStockUseCase;

    public StockController(ListStockUseCase listStockUseCase) {
        this.listStockUseCase = listStockUseCase;
    }

    @GetMapping("/list")
    public Page<ListAllStockRequestDTO> listByCompanyId(
            @AuthenticationPrincipal UserEntity userEntity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        return listStockUseCase.listAll(userEntity, page, size);
    }

    @GetMapping("/list/{id}")
    public StockWithMovementResponseDTO listStockByProductId(
            @AuthenticationPrincipal UserEntity userEntity,
            @PathVariable UUID id,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate initialDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate finalDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        ZoneOffset offset = ZoneOffset.of("-03:00");

        OffsetDateTime initialDateTime = initialDate != null
                ? initialDate.atStartOfDay().atOffset(offset)
                : null;

        OffsetDateTime finalDateTime = finalDate != null
                ? finalDate.plusDays(1).atStartOfDay().atOffset(offset).minusNanos(1)
                : null;

        var filter = new ListProductByIdFilter(type, initialDateTime, finalDateTime, page, size);

        return listStockUseCase.listByProductId(userEntity, id, filter);
    }


}
