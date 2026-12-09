package com.monaly.erpmonaly.infra.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface StockMovementRepository extends JpaRepository<StockMovementEntity, UUID> {
    @Query("""
    select sm from StockMovementEntity sm
        where sm.productId = :productId
          and sm.companyId = :companyId
          and (:type is null or sm.type = :type)
          and (cast(:initialDate as OffsetDateTime) is null or sm.createdAt >= :initialDate)
          and (cast(:finalDate as OffsetDateTime) is null or sm.createdAt <= :finalDate)
    """)
    Page<StockMovementEntity> findPageByProductIdAndCompanyId(
            @Param("productId") UUID productId,
            @Param("companyId") UUID companyId,
            Pageable pageable,
            @Param("type") String type,
            @Param("initialDate") OffsetDateTime initialDate,
            @Param("finalDate") OffsetDateTime finalDate
    );
}
