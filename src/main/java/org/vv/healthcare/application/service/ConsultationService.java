package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.vv.healthcare.domain.model.Consultation;
import org.vv.healthcare.domain.port.in.ConsultationUseCase;
import org.vv.healthcare.domain.port.out.ConsultationPort;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConsultationService implements ConsultationUseCase {

    private final ConsultationPort port;

    @Override
    public Consultation create(Consultation consultation) {
        if (consultation.getId() == null) {
            consultation = Consultation.builder()
                    .id(UUID.randomUUID())
                    .patientId(consultation.getPatientId())
                    .doctorId(consultation.getDoctorId())
                    .date(consultation.getDate())
                    .observations(consultation.getObservations())
                    .diagnostic(consultation.getDiagnostic())
                    .prescriptionText(consultation.getPrescriptionText())
                    .build();
        }
        return port.save(consultation);
    }

    @Override
    public List<Consultation> list(UUID patientId, int page, int size) {
        List<Consultation> all = (patientId != null) ? port.findByPatient(patientId) : port.findAll();
        all = all.stream()
                .sorted(Comparator.comparing(Consultation::getDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
        int from = Math.max(0, page * size);
        int to = Math.min(all.size(), from + size);
        if (from >= to) return List.of();
        return all.subList(from, to);
    }
}
