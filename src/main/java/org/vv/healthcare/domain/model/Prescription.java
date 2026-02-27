package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class Prescription {
    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private LocalDateTime date;
    private List<PrescriptionLine> lignes;

    @Data
    @Builder
    public static class PrescriptionLine {
        private UUID medicamentId;
        private String posologie;
        private String duree;
    }
}
