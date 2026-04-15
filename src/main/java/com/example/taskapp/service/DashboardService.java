package com.example.taskapp.service;

import com.example.taskapp.model.TaskStatus;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final TaskService taskService;

    public DashboardService(TaskService taskService) {
        this.taskService = taskService;
    }

    public Map<TaskStatus, Long> getStatusCounts() {
        return Map.of(
                TaskStatus.PENDING, (long) taskService.listTasks(TaskStatus.PENDING, "date").size(),
                TaskStatus.APPROVED, (long) taskService.listTasks(TaskStatus.APPROVED, "date").size(),
                TaskStatus.REJECTED, (long) taskService.listTasks(TaskStatus.REJECTED, "date").size()
        );
    }
}
