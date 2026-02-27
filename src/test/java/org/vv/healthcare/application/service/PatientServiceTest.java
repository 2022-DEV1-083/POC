package org.vv.healthcare.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vv.healthcare.domain.model.Patient;
import org.vv.healthcare.domain.port.out.PatientPort;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientPort patientPort;

    @Mock
    private CodeGeneratorService codeGeneratorService;

    @InjectMocks
    private PatientService patientService;

    private Patient samplePatient;

    @BeforeEach
    void setUp() {
        samplePatient = Patient.builder()
                .nom("Ben Salah")
                .prenom("Ahmed")
                .cin("12345678")
                .build();
    }

    @Test
    void shouldCreatePatientWithGeneratedCode() {
        // Given
        when(codeGeneratorService.generatePatientCode()).thenReturn("PAT-2026-0001");
        when(patientPort.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Patient created = patientService.createPatient(samplePatient);

        // Then
        assertNotNull(created.getIdentifiantUnique());
        assertEquals("PAT-2026-0001", created.getIdentifiantUnique());
        verify(patientPort).save(any(Patient.class));
    }

    @Test
    void shouldFindPatientById() {
        // Given
        UUID id = UUID.randomUUID();
        samplePatient.setId(id);
        when(patientPort.findById(id)).thenReturn(Optional.of(samplePatient));

        // When
        Patient found = patientService.getPatientById(id);

        // Then
        assertEquals(id, found.getId());
        assertEquals("Ben Salah", found.getNom());
    }

    @Test
    void shouldThrowExceptionWhenPatientNotFound() {
        // Given
        UUID id = UUID.randomUUID();
        when(patientPort.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> patientService.getPatientById(id));
    }
}
