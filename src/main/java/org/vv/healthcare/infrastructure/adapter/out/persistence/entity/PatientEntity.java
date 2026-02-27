package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "patients")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientEntity {
    @Id
    private UUID id;
    private String cin;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String identifiantLabes;
    private String regimeCNAM;
    private String identifiantUnique;
    private String antecedents;
    private String allergies;
    private String groupeSanguin;
}
