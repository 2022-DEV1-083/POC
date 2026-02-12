package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.Patient;
import java.util.List;
import java.util.UUID;

public interface PatientUseCase {
    Patient createPatient(Patient patient);
    List<Patient> getAllPatients();
    Patient getPatientById(UUID id);
}
