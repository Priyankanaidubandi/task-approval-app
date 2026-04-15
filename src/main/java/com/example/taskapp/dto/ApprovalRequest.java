package com.example.taskapp.dto;

import com.example.taskapp.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public class ApprovalRequest {

    @NotNull
    private TaskStatus status;

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
