package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class Consultation {
    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private LocalDateTime date;
    private String observations;
    private String diagnostic;
    private String prescriptionText;
    private Double poids;
    private String tension;
    private Double temperature;
    private Integer frequenceCardiaque;
}
