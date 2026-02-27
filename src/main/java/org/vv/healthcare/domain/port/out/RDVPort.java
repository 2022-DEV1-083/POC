package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.RDV;
import java.time.LocalDateTime;
import java.util.List;

public interface RDVPort {
    RDV save(RDV rdv);
    List<RDV> findByDateBetween(LocalDateTime start, LocalDateTime end);
    List<RDV> findAll();
}
