package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.LabAnalysisEntity;
import java.util.List;
import java.util.UUID;

public interface LabAnalysisJpaRepository extends JpaRepository<LabAnalysisEntity, UUID> {
    List<LabAnalysisEntity> findByPatientId(UUID patientId);
    List<LabAnalysisEntity> findByStatut(String statut);
}
