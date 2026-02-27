package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.domain.model.Invoice;
import org.vv.healthcare.domain.port.in.BillingUseCase;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.FacturationApi;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BillingRestController implements FacturationApi {

    private final BillingUseCase billingUseCase;

    @Override
    public ResponseEntity<List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice>> facturationFacturesGet(UUID patientId) {
        List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice> restInvoices = billingUseCase.getPatientInvoices(patientId).stream()
                .map(this::toRestModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(restInvoices);
    }

    @Override
    public ResponseEntity<org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice> facturationFacturesPost(org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice invoice) {
        Invoice domainInvoice = billingUseCase.generateInvoice(
                invoice.getPatientId(),
                invoice.getDetails().stream()
                        .map(d -> Invoice.InvoiceDetail.builder()
                                .description(d.getDescription())
                                .montant(d.getMontant())
                                .build())
                        .collect(Collectors.toList())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toRestModel(domainInvoice));
    }

    private org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice toRestModel(Invoice i) {
        org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice rest = new org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice();
        rest.setId(i.getId());
        rest.setPatientId(i.getPatientId());
        if (i.getDate() != null) {
            rest.setDate(i.getDate().atOffset(ZoneOffset.UTC));
        }
        rest.setMontantTotal(i.getMontantTotal());
        if (i.getStatut() != null) {
            rest.setStatut(org.vv.healthcare.infrastructure.adapter.in.rest.model.Invoice.StatutEnum.fromValue(i.getStatut().name()));
        }
        if (i.getDetails() != null) {
            rest.setDetails(i.getDetails().stream()
                    .map(d -> {
                        org.vv.healthcare.infrastructure.adapter.in.rest.model.InvoiceDetailsInner restDetail = new org.vv.healthcare.infrastructure.adapter.in.rest.model.InvoiceDetailsInner();
                        restDetail.setDescription(d.getDescription());
                        restDetail.setMontant(d.getMontant());
                        return restDetail;
                    })
                    .collect(Collectors.toList()));
        }
        return rest;
    }
}
