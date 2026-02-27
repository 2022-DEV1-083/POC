package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.StockItemEntity;
import java.util.UUID;

public interface StockItemJpaRepository extends JpaRepository<StockItemEntity, UUID> {
}
