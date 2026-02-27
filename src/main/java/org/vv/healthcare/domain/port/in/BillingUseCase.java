package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.Invoice;
import java.util.List;
import java.util.UUID;

public interface BillingUseCase {
    Invoice generateInvoice(UUID patientId, List<Invoice.InvoiceDetail> details);
    List<Invoice> getPatientInvoices(UUID patientId);
    Invoice payInvoice(UUID invoiceId);
}
