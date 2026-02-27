package org.vv.healthcare.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.PersonnelEntity;
import java.util.List;
import java.util.UUID;

public interface PersonnelJpaRepository extends JpaRepository<PersonnelEntity, UUID> {
    List<PersonnelEntity> findByRole(String role);
}
