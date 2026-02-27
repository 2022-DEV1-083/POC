package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.RDV;
import java.time.LocalDate;
import java.util.List;

public interface RDVUseCase {
    RDV createRDV(RDV rdv);
    List<RDV> getRDVsByDate(LocalDate date);
    List<RDV> getAllRDVs();
}
