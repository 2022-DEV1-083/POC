package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.vv.healthcare.domain.model.LabAnalysis;
import org.vv.healthcare.domain.port.in.LabUseCase;
import org.vv.healthcare.domain.port.out.LabAnalysisPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LabService implements LabUseCase {

    private final LabAnalysisPort port;

    @Override
    public LabAnalysis requestAnalysis(UUID patientId, UUID doctorId, String typeAnalyse) {
        LabAnalysis analysis = LabAnalysis.builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .typeAnalyse(typeAnalyse)
                .dateDemande(LocalDateTime.now())
                .statut(LabAnalysis.Statut.DEMANDE)
                .build();
        return port.save(analysis);
    }

    @Override
    public LabAnalysis submitResults(UUID analysisId, String resultat, String unite, String reference) {
        LabAnalysis analysis = port.findById(analysisId).orElseThrow(() -> new RuntimeException("Analyse non trouvée"));
        analysis.setResultat(resultat);
        analysis.setUnite(unite);
        analysis.setValeursReference(reference);
        analysis.setDateResultat(LocalDateTime.now());
        analysis.setStatut(LabAnalysis.Statut.TERMINE);
        return port.save(analysis);
    }

    @Override
    public List<LabAnalysis> getPatientAnalyses(UUID patientId) {
        return port.findByPatientId(patientId);
    }

    @Override
    public List<LabAnalysis> getAllAnalyses() {
        return port.findAll();
    }
}
