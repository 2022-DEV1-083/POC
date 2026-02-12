package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Consultation;

import java.util.List;
import java.util.UUID;

public interface ConsultationPort {
    Consultation save(Consultation consultation);
    List<Consultation> findByPatient(UUID patientId);
    List<Consultation> findAll();
}
