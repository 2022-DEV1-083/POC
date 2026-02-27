package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.LabAnalysis;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LabAnalysisPort {
    LabAnalysis save(LabAnalysis analysis);
    List<LabAnalysis> findAll();
    List<LabAnalysis> findByPatientId(UUID patientId);
    Optional<LabAnalysis> findById(UUID id);
}
