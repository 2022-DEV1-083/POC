package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "consultations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationEntity {
    @Id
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
