package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.ConsultationEntity;
import java.util.List;
import java.util.UUID;

public interface ConsultationJpaRepository extends JpaRepository<ConsultationEntity, UUID> {
    List<ConsultationEntity> findByPatientId(UUID patientId);
}
