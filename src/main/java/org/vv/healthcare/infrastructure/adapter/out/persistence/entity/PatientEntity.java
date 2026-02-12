package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientEntity {
    private UUID id;
    private String cin;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String identifiantLabes;
    private String regimeCNAM;
    private String identifiantUnique;
}
