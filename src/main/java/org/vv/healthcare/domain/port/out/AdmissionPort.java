package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Admission;

import java.util.List;

public interface AdmissionPort {
    Admission save(Admission admission);
    List<Admission> findAll();
}
