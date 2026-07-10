package com.Bivek.hrm.dto.request;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LeaveRequest {
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private Long employeeId;
}
