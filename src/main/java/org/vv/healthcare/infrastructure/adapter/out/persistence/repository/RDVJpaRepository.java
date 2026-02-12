package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.RDVEntity;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface RDVJpaRepository extends JpaRepository<RDVEntity, UUID> {
    List<RDVEntity> findByDateHeureBetween(LocalDateTime start, LocalDateTime end);
}
