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
@Table(name = "rdvs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RDVEntity {
    @Id
    private UUID id;
    private UUID patientId;
    private LocalDateTime dateHeure;
    private String motif;
    private String statut;
}
