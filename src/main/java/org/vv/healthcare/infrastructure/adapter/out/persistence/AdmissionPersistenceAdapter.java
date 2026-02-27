package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.Admission;
import org.vv.healthcare.domain.port.out.AdmissionPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.AdmissionEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.AdmissionJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class AdmissionPersistenceAdapter implements AdmissionPort {

    private final AdmissionJpaRepository repository;

    @Override
    public Admission save(Admission admission) {
        AdmissionEntity entity = toEntity(admission);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Admission> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Admission> findByPatientId(UUID patientId) {
        return repository.findByPatientId(patientId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Admission> findByStatut(Admission.Statut statut) {
        return repository.findByStatut(statut.name()).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Admission> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private AdmissionEntity toEntity(Admission a) {
        return AdmissionEntity.builder()
                .id(a.getId())
                .patientId(a.getPatientId())
                .roomId(a.getRoomId())
                .dateEntree(a.getDateEntree())
                .dateSortiePrevue(a.getDateSortiePrevue())
                .motif(a.getMotif())
                .statut(a.getStatut() != null ? a.getStatut().name() : null)
                .build();
    }

    private Admission toDomain(AdmissionEntity e) {
        return Admission.builder()
                .id(e.getId())
                .patientId(e.getPatientId())
                .roomId(e.getRoomId())
                .dateEntree(e.getDateEntree())
                .dateSortiePrevue(e.getDateSortiePrevue())
                .motif(e.getMotif())
                .statut(e.getStatut() != null ? Admission.Statut.valueOf(e.getStatut()) : null)
                .build();
    }
}
