package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.vv.healthcare.domain.model.Invoice;
import org.vv.healthcare.domain.port.in.BillingUseCase;
import org.vv.healthcare.domain.port.out.InvoicePort;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillingService implements BillingUseCase {

    private final InvoicePort invoicePort;

    @Override
    public Invoice generateInvoice(UUID patientId, List<Invoice.InvoiceDetail> details) {
        double total = details.stream().mapToDouble(Invoice.InvoiceDetail::getMontant).sum();
        Invoice invoice = Invoice.builder()
                .patientId(patientId)
                .date(LocalDateTime.now())
                .details(details)
                .montantTotal(total)
                .statut(Invoice.Status.EN_ATTENTE)
                .build();
        return invoicePort.save(invoice);
    }

    @Override
    public List<Invoice> getPatientInvoices(UUID patientId) {
        if (patientId == null || patientId.toString().isEmpty()) {
            return invoicePort.findAll();
        }
        return invoicePort.findByPatientId(patientId);
    }

    @Override
    public Invoice payInvoice(UUID invoiceId) {
        Invoice invoice = invoicePort.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));
        invoice.setStatut(Invoice.Status.PAYE);
        return invoicePort.save(invoice);
    }
}
