package com.taskmanager.restapi.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class TaskRequest {
    private String title;
    private String description;
    private String status; // "TODO", "IN_PROGRESS", "DONE"
    private String priority; // "LOW", "MEDIUM", "HIGH"
    private LocalDate dueDate;
    private Long categoryId; // optional
}