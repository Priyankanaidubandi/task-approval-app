package com.example.taskapp.dto;

import com.example.taskapp.model.Priority;
import com.example.taskapp.model.Task;
import com.example.taskapp.model.TaskStatus;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        LocalDateTime taskDateTime,
        LocalDateTime createdDate,
        Long assignedUserId,
        String assignedUserName
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getTaskDateTime(),
                task.getCreatedDate(),
                task.getAssignedUser().getId(),
                task.getAssignedUser().getName()
        );
    }
}
