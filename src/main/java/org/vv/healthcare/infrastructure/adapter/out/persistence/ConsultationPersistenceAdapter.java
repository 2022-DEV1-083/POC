package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.Consultation;
import org.vv.healthcare.domain.port.out.ConsultationPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.ConsultationEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.ConsultationJpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class ConsultationPersistenceAdapter implements ConsultationPort {

    private final ConsultationJpaRepository repository;

    @Override
    public Consultation save(Consultation consultation) {
        ConsultationEntity entity = toEntity(consultation);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Consultation> findByPatient(UUID patientId) {
        return repository.findByPatientId(patientId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Consultation> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private ConsultationEntity toEntity(Consultation c) {
        return ConsultationEntity.builder()
                .id(c.getId())
                .patientId(c.getPatientId())
                .doctorId(c.getDoctorId())
                .date(c.getDate())
                .observations(c.getObservations())
                .diagnostic(c.getDiagnostic())
                .prescriptionText(c.getPrescriptionText())
                .poids(c.getPoids())
                .tension(c.getTension())
                .temperature(c.getTemperature())
                .frequenceCardiaque(c.getFrequenceCardiaque())
                .build();
    }

    private Consultation toDomain(ConsultationEntity entity) {
        return Consultation.builder()
                .id(entity.getId())
                .patientId(entity.getPatientId())
                .doctorId(entity.getDoctorId())
                .date(entity.getDate())
                .observations(entity.getObservations())
                .diagnostic(entity.getDiagnostic())
                .prescriptionText(entity.getPrescriptionText())
                .poids(entity.getPoids())
                .tension(entity.getTension())
                .temperature(entity.getTemperature())
                .frequenceCardiaque(entity.getFrequenceCardiaque())
                .build();
    }
}
