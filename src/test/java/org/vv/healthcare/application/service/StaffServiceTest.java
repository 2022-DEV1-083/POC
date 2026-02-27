package org.vv.healthcare.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vv.healthcare.domain.model.Personnel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    @Mock
    private CodeGeneratorService codeGenerator;

    @InjectMocks
    private StaffService staffService;

    private Personnel doctor;

    @BeforeEach
    void setUp() {
        doctor = Personnel.builder()
                .nom("Gammoudi")
                .prenom("Mohamed")
                .role(Personnel.Role.MEDECIN)
                .departement("Cardiologie")
                .build();
    }

    @Test
    void shouldRegisterStaffWithCode() {
        // Given
        when(codeGenerator.generateStaffCode("MEDECIN")).thenReturn("DOC-1001");

        // When
        Personnel registered = staffService.registerStaff(doctor);

        // Then
        assertEquals("DOC-1001", registered.getCode());
        verify(codeGenerator).generateStaffCode("MEDECIN");
    }

    @Test
    void shouldFilterByRole() {
        // Given
        when(codeGenerator.generateStaffCode(anyString())).thenReturn("CODE");
        staffService.registerStaff(doctor);
        
        Personnel nurse = Personnel.builder()
                .nom("Trabelsi")
                .prenom("Sonia")
                .role(Personnel.Role.INFIRMIER)
                .build();
        staffService.registerStaff(nurse);

        // When
        List<Personnel> doctors = staffService.getStaffByRole(Personnel.Role.MEDECIN);

        // Then
        assertEquals(1, doctors.size());
        assertEquals(Personnel.Role.MEDECIN, doctors.get(0).getRole());
    }
}
