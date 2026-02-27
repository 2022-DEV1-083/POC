package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.TarificationEntity;
import java.util.UUID;

public interface TarificationJpaRepository extends JpaRepository<TarificationEntity, UUID> {
}
