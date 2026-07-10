package com.Bivek.hrm.dto.response;

import lombok.Data;
import java.time.LocalDate;

@Data
public class TaskResponse {
    private Long taskId;
    private String title;
    private String description;
    private String status;
    private String priority;
    private LocalDate dueDate;
    private String employeeName;
}