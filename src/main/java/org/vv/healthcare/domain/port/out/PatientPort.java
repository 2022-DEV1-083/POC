package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Patient;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatientPort {
    Patient save(Patient patient);
    List<Patient> findAll();
    Optional<Patient> findById(UUID id);
}
