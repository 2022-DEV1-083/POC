package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RDVEntity {
    private UUID id;
    private UUID patientId;
    private LocalDateTime dateHeure;
    private String motif;
    private String statut;
}
