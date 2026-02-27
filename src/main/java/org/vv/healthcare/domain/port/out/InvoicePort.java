package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Invoice;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoicePort {
    Invoice save(Invoice invoice);
    List<Invoice> findByPatientId(UUID patientId);
    List<Invoice> findAll();
    Optional<Invoice> findById(UUID id);
}
