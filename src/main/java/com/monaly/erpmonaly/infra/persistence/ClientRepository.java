package com.monaly.erpmonaly.infra.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {
    @Query("""
            select  c
            from ClientEntity c
            where c.companyId = :companyId
              and c.deletedAt is null
              and (:name is null or lower(c.name) like lower(concat('%', cast(:name as String), '%')))
              and (:document is null or c.document = :document)
            """)
    Page<ClientEntity> findAllByCompanyId(
            @Param("companyId") UUID company_id,
            @Param("name") String name,
            @Param("document") String document,
            Pageable pageable
    );
}
