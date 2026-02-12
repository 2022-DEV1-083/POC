package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class Room {
    private UUID id;
    private String numero;
    private String type; // CONSULTATION, BLOC, HOSPITALISATION, REANIMATION
    private boolean occupee;
    private Integer capacite;
}
