package com.Bivek.hrm.dto.response;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LeaveResponse {
    private Long leaveId;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;
    private String employeeName;
}