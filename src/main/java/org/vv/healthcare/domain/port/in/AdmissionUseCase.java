package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.Admission;

import java.util.List;
import java.util.UUID;

public interface AdmissionUseCase {
    Admission create(Admission admission);
    List<Admission> list(int page, int size);
}
