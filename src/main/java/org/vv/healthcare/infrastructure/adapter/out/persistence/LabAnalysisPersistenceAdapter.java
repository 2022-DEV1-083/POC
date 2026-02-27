package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.LabAnalysis;
import org.vv.healthcare.domain.port.out.LabAnalysisPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.LabAnalysisEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.LabAnalysisJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class LabAnalysisPersistenceAdapter implements LabAnalysisPort {

    private final LabAnalysisJpaRepository repository;

    @Override
    public LabAnalysis save(LabAnalysis analysis) {
        LabAnalysisEntity entity = toEntity(analysis);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<LabAnalysis> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<LabAnalysis> findByPatientId(UUID patientId) {
        return repository.findByPatientId(patientId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<LabAnalysis> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private LabAnalysisEntity toEntity(LabAnalysis a) {
        return LabAnalysisEntity.builder()
                .id(a.getId())
                .patientId(a.getPatientId())
                .doctorId(a.getDoctorId())
                .typeAnalyse(a.getTypeAnalyse())
                .dateDemande(a.getDateDemande())
                .dateResultat(a.getDateResultat())
                .resultat(a.getResultat())
                .unite(a.getUnite())
                .valeursReference(a.getValeursReference())
                .statut(a.getStatut() != null ? a.getStatut().name() : null)
                .build();
    }

    private LabAnalysis toDomain(LabAnalysisEntity e) {
        return LabAnalysis.builder()
                .id(e.getId())
                .patientId(e.getPatientId())
                .doctorId(e.getDoctorId())
                .typeAnalyse(e.getTypeAnalyse())
                .dateDemande(e.getDateDemande())
                .dateResultat(e.getDateResultat())
                .resultat(e.getResultat())
                .unite(e.getUnite())
                .valeursReference(e.getValeursReference())
                .statut(e.getStatut() != null ? LabAnalysis.Statut.valueOf(e.getStatut()) : null)
                .build();
    }
}
