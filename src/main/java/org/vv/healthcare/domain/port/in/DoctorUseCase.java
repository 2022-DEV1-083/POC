package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.Doctor;

import java.util.List;

public interface DoctorUseCase {
    List<Doctor> list(String specialite, int page, int size);
}
