package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.RoomEntity;
import java.util.List;
import java.util.UUID;

public interface RoomJpaRepository extends JpaRepository<RoomEntity, UUID> {
    List<RoomEntity> findByType(String type);
}
