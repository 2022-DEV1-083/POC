package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomEntity {
    @Id
    private UUID id;
    private String numero;
    private String type; // CONSULTATION, BLOC, HOSPITALISATION, REANIMATION, URGENCE
    private boolean occupee;
    private Integer capacite;
}
