package org.vv.healthcare.application.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicLong;
import java.time.LocalDate;

@Service
public class CodeGeneratorService {

    private final AtomicLong patientCounter = new AtomicLong(1000);
    private final AtomicLong doctorCounter = new AtomicLong(100);
    private final AtomicLong staffCounter = new AtomicLong(500);

    public String generatePatientCode() {
        return "PAT-" + LocalDate.now().getYear() + "-" + String.format("%05d", patientCounter.incrementAndGet());
    }

    public String generateDoctorCode() {
        return "DOC-" + doctorCounter.incrementAndGet();
    }

    public String generateStaffCode(String role) {
        String prefix = role.substring(0, 3).toUpperCase();
        return prefix + "-" + staffCounter.incrementAndGet();
    }
}
