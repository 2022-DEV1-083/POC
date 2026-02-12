package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.Consultation;

import java.util.List;
import java.util.UUID;

public interface ConsultationUseCase {
    Consultation create(Consultation consultation);
    List<Consultation> list(UUID patientId, int page, int size);
}
