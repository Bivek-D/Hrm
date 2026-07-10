package com.Bivek.hrm.dto.request;

import lombok.Data;
import java.time.LocalDate;

@Data
public class TaskRequest {
    private String title;
    private String description;
    private String priority;
    private LocalDate dueDate;
    private Long employeeId;
}