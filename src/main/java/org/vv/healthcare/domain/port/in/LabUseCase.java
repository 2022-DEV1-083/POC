package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.LabAnalysis;
import java.util.List;
import java.util.UUID;

public interface LabUseCase {
    LabAnalysis requestAnalysis(UUID patientId, UUID doctorId, String typeAnalyse);
    LabAnalysis submitResults(UUID analysisId, String resultat, String unite, String reference);
    List<LabAnalysis> getPatientAnalyses(UUID patientId);
    List<LabAnalysis> getAllAnalyses();
}
