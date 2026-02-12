package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Doctor;

import java.util.List;

public interface DoctorPort {
    List<Doctor> findAll();
    List<Doctor> findBySpecialite(String specialite);
}
