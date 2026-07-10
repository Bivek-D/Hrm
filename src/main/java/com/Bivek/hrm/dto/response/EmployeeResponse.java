package com.Bivek.hrm.dto.response;

import lombok.Data;
import java.time.LocalDate;

@Data
public class EmployeeResponse {
    private Long employeeId;
    private String name;
    private String email;
    private String department;
    private String designation;
    private String phone;
    private LocalDate joiningDate;
}
