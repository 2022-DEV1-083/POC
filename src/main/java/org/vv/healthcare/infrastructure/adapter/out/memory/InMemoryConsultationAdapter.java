package org.vv.healthcare.infrastructure.adapter.out.memory;

import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.Consultation;
import org.vv.healthcare.domain.port.out.ConsultationPort;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryConsultationAdapter implements ConsultationPort {

    private final ConcurrentHashMap<UUID, Consultation> store = new ConcurrentHashMap<>();

    @Override
    public Consultation save(Consultation consultation) {
        UUID id = consultation.getId() != null ? consultation.getId() : UUID.randomUUID();
        Consultation saved = Consultation.builder()
                .id(id)
                .patientId(consultation.getPatientId())
                .doctorId(consultation.getDoctorId())
                .date(consultation.getDate())
                .observations(consultation.getObservations())
                .diagnostic(consultation.getDiagnostic())
                .prescriptionText(consultation.getPrescriptionText())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public List<Consultation> findByPatient(UUID patientId) {
        return store.values().stream()
                .filter(c -> patientId != null && patientId.equals(c.getPatientId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Consultation> findAll() {
        return new ArrayList<>(store.values());
    }
}
