package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "admissions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionEntity {
    @Id
    private UUID id;
    private UUID patientId;
    private UUID roomId;
    private LocalDateTime dateEntree;
    private LocalDateTime dateSortiePrevue;
    private String motif;
    private String statut; // EN_COURS, TERMINE, TRANSFERE
}
