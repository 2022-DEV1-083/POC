package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.domain.model.Patient;
import org.vv.healthcare.domain.port.in.PatientUseCase;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PatientRestController implements org.vv.healthcare.infrastructure.adapter.in.rest.api.PatientsApi {

    private final PatientUseCase patientUseCase;

    @Override
    public ResponseEntity<org.vv.healthcare.infrastructure.adapter.in.rest.model.PagePatient> patientsGet(Integer page, Integer size, String sort, String query) {
        List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Patient> patients = patientUseCase.getAllPatients().stream()
                .filter(p -> query == null || query.isEmpty() || 
                        (p.getNom() != null && p.getNom().toLowerCase().contains(query.toLowerCase())) || 
                        (p.getPrenom() != null && p.getPrenom().toLowerCase().contains(query.toLowerCase())) ||
                        (p.getCin() != null && p.getCin().contains(query)))
                .map(this::toRestModel)
                .toList();
        long total = patients.size();
        org.vv.healthcare.infrastructure.adapter.in.rest.model.PagePatient pageDto = new org.vv.healthcare.infrastructure.adapter.in.rest.model.PagePatient();
        pageDto.setContent(patients);
        pageDto.setPage(page != null ? page : 0);
        pageDto.setSize(size != null ? size : patients.size());
        pageDto.setTotalElements(total);
        pageDto.setTotalPages(1);
        return ResponseEntity.ok(pageDto);
    }

    @Override
    public ResponseEntity<org.vv.healthcare.infrastructure.adapter.in.rest.model.Patient> patientsPost(org.vv.healthcare.infrastructure.adapter.in.rest.model.PatientInput patientInput) {
        Patient saved = patientUseCase.createPatient(toDomain(patientInput));
        return ResponseEntity.status(HttpStatus.CREATED).body(toRestModel(saved));
    }

    @Override
    public ResponseEntity<org.vv.healthcare.infrastructure.adapter.in.rest.model.Patient> patientsIdGet(java.util.UUID id) {
        Patient patient = patientUseCase.getPatientById(id);
        return ResponseEntity.ok(toRestModel(patient));
    }

    private Patient toDomain(org.vv.healthcare.infrastructure.adapter.in.rest.model.PatientInput input) {
        return Patient.builder()
                .cin(input.getCin())
                .nom(input.getNom())
                .prenom(input.getPrenom())
                .dateNaissance(input.getDateNaissance())
                .regimeCNAM(input.getRegimeCNAM())
                .antecedents(input.getAntecedents())
                .allergies(input.getAllergies())
                .groupeSanguin(input.getGroupeSanguin())
                .build();
    }

    private org.vv.healthcare.infrastructure.adapter.in.rest.model.Patient toRestModel(Patient patient) {
        org.vv.healthcare.infrastructure.adapter.in.rest.model.Patient p = new org.vv.healthcare.infrastructure.adapter.in.rest.model.Patient();
        p.setId(patient.getId());
        p.setCin(patient.getCin());
        p.setNom(patient.getNom());
        p.setPrenom(patient.getPrenom());
        p.setDateNaissance(patient.getDateNaissance());
        p.setRegimeCNAM(patient.getRegimeCNAM());
        p.setIdentifiantLabes(patient.getIdentifiantLabes());
        p.setIdentifiantUnique(patient.getIdentifiantUnique());
        p.setAntecedents(patient.getAntecedents());
        p.setAllergies(patient.getAllergies());
        p.setGroupeSanguin(patient.getGroupeSanguin());
        return p;
    }
}
