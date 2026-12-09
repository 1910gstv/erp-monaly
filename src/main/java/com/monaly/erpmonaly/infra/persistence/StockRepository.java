package com.monaly.erpmonaly.infra.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface StockRepository extends JpaRepository<StockEntity, UUID> {
    //@Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StockEntity> findByProductIdAndCompanyId(UUID productId, UUID companyId);
    Page<StockEntity> findAllByCompanyId(UUID companyId, Pageable pageable);
}
