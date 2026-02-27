package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.ConsultationsApi;
import org.vv.healthcare.infrastructure.adapter.in.rest.model.Consultation;
import org.vv.healthcare.infrastructure.adapter.in.rest.model.ConsultationInput;
import org.vv.healthcare.infrastructure.adapter.in.rest.model.PageConsultation;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.vv.healthcare.domain.port.in.ConsultationUseCase;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ConsultationRestController implements ConsultationsApi {

    private final ConsultationUseCase consultationUseCase;

    @Override
    public ResponseEntity<PageConsultation> consultationsGet(UUID patientId, Integer page, Integer size) {
        int p = page != null ? page : 0;
        int s = size != null ? size : 20;
        List<org.vv.healthcare.domain.model.Consultation> domainList = consultationUseCase.list(patientId, p, s);
        
        List<Consultation> restList = domainList.stream().map(this::toRestModel).toList();
        
        PageConsultation pageDto = new PageConsultation();
        pageDto.setContent(restList);
        pageDto.setPage(p);
        pageDto.setSize(s);
        pageDto.setTotalElements((long) restList.size());
        pageDto.setTotalPages(1);
        
        return ResponseEntity.ok(pageDto);
    }

    @Override
    public ResponseEntity<Consultation> consultationsPost(ConsultationInput consultationInput) {
        org.vv.healthcare.domain.model.Consultation domain = org.vv.healthcare.domain.model.Consultation.builder()
                .patientId(consultationInput.getPatientId())
                .doctorId(consultationInput.getDoctorId())
                .date(java.time.LocalDateTime.now())
                .observations(consultationInput.getObservations())
                .diagnostic(consultationInput.getDiagnostic())
                .prescriptionText(consultationInput.getPrescriptionText())
                .poids(consultationInput.getPoids() != null ? consultationInput.getPoids().doubleValue() : null)
                .tension(consultationInput.getTension())
                .temperature(consultationInput.getTemperature() != null ? consultationInput.getTemperature().doubleValue() : null)
                .frequenceCardiaque(consultationInput.getFrequenceCardiaque())
                .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(toRestModel(consultationUseCase.create(domain)));
    }

    private Consultation toRestModel(org.vv.healthcare.domain.model.Consultation c) {
        Consultation rest = new Consultation();
        rest.setId(c.getId());
        rest.setPatientId(c.getPatientId());
        rest.setDoctorId(c.getDoctorId());
        if (c.getDate() != null) rest.setDate(c.getDate().atOffset(ZoneOffset.UTC));
        rest.setObservations(c.getObservations());
        rest.setDiagnostic(c.getDiagnostic());
        rest.setPrescriptionText(c.getPrescriptionText());
        rest.setPoids(c.getPoids() != null ? java.math.BigDecimal.valueOf(c.getPoids()) : null);
        rest.setTension(c.getTension());
        rest.setTemperature(c.getTemperature() != null ? java.math.BigDecimal.valueOf(c.getTemperature()) : null);
        rest.setFrequenceCardiaque(c.getFrequenceCardiaque());
        return rest;
    }
}
