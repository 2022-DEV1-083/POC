package org.vv.healthcare.infrastructure.adapter.out.memory;

import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.Patient;
import org.vv.healthcare.domain.port.out.PatientPort;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryPatientAdapter implements PatientPort {

    private final Map<java.util.UUID, Patient> store = new ConcurrentHashMap<>();

    @Override
    public Patient save(Patient patient) {
        java.util.UUID id = patient.getId() != null ? patient.getId() : java.util.UUID.randomUUID();
        Patient toSave = Patient.builder()
                .id(id)
                .cin(patient.getCin())
                .nom(patient.getNom())
                .prenom(patient.getPrenom())
                .dateNaissance(patient.getDateNaissance())
                .identifiantLabes(patient.getIdentifiantLabes())
                .regimeCNAM(patient.getRegimeCNAM())
                .identifiantUnique(patient.getIdentifiantUnique())
                .build();
        store.put(id, toSave);
        return toSave;
    }

    @Override
    public List<Patient> findAll() {
        return store.values().stream().collect(Collectors.toList());
    }

    @Override
    public Optional<Patient> findById(java.util.UUID id) {
        return Optional.ofNullable(store.get(id));
    }
}
