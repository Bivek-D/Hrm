package com.Bivek.hrm.dto.request;

import lombok.Data;
import java.time.LocalDate;

@Data
public class EmployeeRequest {
    private String name;
    private String email;
    private String department;
    private String designation;
    private String phone;
    private LocalDate joiningDate;
    private Long userId;
}