package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.vv.healthcare.domain.model.Patient;
import org.vv.healthcare.domain.port.in.PatientUseCase;
import org.vv.healthcare.domain.port.out.PatientPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientService implements PatientUseCase {

    private final PatientPort patientPort;
    private final CodeGeneratorService codeGeneratorService;

    @Override
    public Patient createPatient(Patient patient) {
        if (patient.getIdentifiantUnique() == null) {
            patient.setIdentifiantUnique(codeGeneratorService.generatePatientCode());
        }
        return patientPort.save(patient);
    }

    @Override
    public List<Patient> getAllPatients() {
        return patientPort.findAll();
    }

    @Override
    public Patient getPatientById(UUID id) {
        return patientPort.findById(id).orElseThrow(() -> new RuntimeException("Patient non trouvé"));
    }
}
