package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class Room {
    public enum Type { CONSULTATION, BLOC, HOSPITALISATION, REANIMATION, URGENCE }
    
    private UUID id;
    private String numero;
    private Type type;
    private boolean occupee;
    private Integer capacite;
}
