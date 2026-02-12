package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class RDV {
    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private LocalDateTime dateHeure;
    private String motif;
    private String statut;

    public enum StatutRDV {
        CONFIRME, ANNULE, EN_ATTENTE, TERMINE
    }
}
