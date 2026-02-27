package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lab_analyses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabAnalysisEntity {
    @Id
    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private String typeAnalyse; // NFS, Glycémie, Urée, Créat, etc.
    private LocalDateTime dateDemande;
    private LocalDateTime dateResultat;
    private String resultat;
    private String unite;
    private String valeursReference;
    private String statut; // DEMANDE, EN_COURS, TERMINE
}
