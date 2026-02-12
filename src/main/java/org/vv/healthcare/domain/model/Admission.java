package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class Admission {
    private UUID id;
    private UUID patientId;
    private UUID roomId;
    private LocalDateTime dateEntree;
    private LocalDateTime dateSortiePrevue;
    private String motif;
    private String statut; // EN_COURS, TERMINE, TRANSFERE
}
