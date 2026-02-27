package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Admission;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdmissionPort {
    Admission save(Admission admission);
    List<Admission> findAll();
    List<Admission> findByPatientId(UUID patientId);
    List<Admission> findByStatut(Admission.Statut statut);
    Optional<Admission> findById(UUID id);
}
