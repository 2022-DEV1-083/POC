package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.AdmissionEntity;
import java.util.List;
import java.util.UUID;

public interface AdmissionJpaRepository extends JpaRepository<AdmissionEntity, UUID> {
    List<AdmissionEntity> findByPatientId(UUID patientId);
    List<AdmissionEntity> findByStatut(String statut);
}
