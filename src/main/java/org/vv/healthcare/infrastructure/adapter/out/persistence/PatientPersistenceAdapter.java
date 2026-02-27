package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.vv.healthcare.domain.model.Patient;
import org.vv.healthcare.domain.port.out.PatientPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.PatientEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.PatientJpaRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class PatientPersistenceAdapter implements PatientPort {

    private final PatientJpaRepository repository;

    @Override
    public Patient save(Patient patient) {
        PatientEntity entity = toEntity(patient);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Patient> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Patient> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private PatientEntity toEntity(Patient patient) {
        return PatientEntity.builder()
                .id(patient.getId())
                .cin(patient.getCin())
                .nom(patient.getNom())
                .prenom(patient.getPrenom())
                .dateNaissance(patient.getDateNaissance())
                .identifiantLabes(patient.getIdentifiantLabes())
                .regimeCNAM(patient.getRegimeCNAM())
                .identifiantUnique(patient.getIdentifiantUnique())
                .build();
    }

    private Patient toDomain(PatientEntity entity) {
        return Patient.builder()
                .id(entity.getId())
                .cin(entity.getCin())
                .nom(entity.getNom())
                .prenom(entity.getPrenom())
                .dateNaissance(entity.getDateNaissance())
                .identifiantLabes(entity.getIdentifiantLabes())
                .regimeCNAM(entity.getRegimeCNAM())
                .identifiantUnique(entity.getIdentifiantUnique())
                .build();
    }
}
