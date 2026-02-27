package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.Personnel;
import java.util.List;
import java.util.UUID;

public interface StaffUseCase {
    Personnel registerStaff(Personnel personnel);
    List<Personnel> getAllStaff();
    List<Personnel> getStaffByRole(Personnel.Role role);
}
