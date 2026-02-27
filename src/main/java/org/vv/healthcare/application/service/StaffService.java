package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.vv.healthcare.domain.model.Personnel;
import org.vv.healthcare.domain.port.in.StaffUseCase;
import org.vv.healthcare.domain.port.out.PersonnelPort;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService implements StaffUseCase {
    
    private final CodeGeneratorService codeGenerator;
    private final PersonnelPort personnelPort;

    @Override
    public Personnel registerStaff(Personnel personnel) {
        if (personnel.getCode() == null) {
            personnel.setCode(codeGenerator.generateStaffCode(personnel.getRole().name()));
        }
        return personnelPort.save(personnel);
    }

    @Override
    public List<Personnel> getAllStaff() {
        return personnelPort.findAll();
    }

    @Override
    public List<Personnel> getStaffByRole(Personnel.Role role) {
        return personnelPort.findByRole(role);
    }
}
