package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.InvoiceEntity;
import java.util.List;
import java.util.UUID;

public interface InvoiceJpaRepository extends JpaRepository<InvoiceEntity, UUID> {
    List<InvoiceEntity> findByPatientId(UUID patientId);
}
