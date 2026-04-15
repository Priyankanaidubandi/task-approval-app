package com.example.taskapp.controller;

import com.example.taskapp.dto.ApprovalRequest;
import com.example.taskapp.dto.TaskRequest;
import com.example.taskapp.dto.TaskResponse;
import com.example.taskapp.model.TaskStatus;
import com.example.taskapp.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
public class TaskRestController {

    private final TaskService taskService;

    public TaskRestController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping(consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@Valid @RequestBody TaskRequest request) {
        return TaskResponse.from(taskService.createTask(request));
    }

    @GetMapping(produces = "application/json")
    public List<TaskResponse> listTasks(@RequestParam(required = false) TaskStatus status,
                                        @RequestParam(defaultValue = "date") String sort) {
        return taskService.listTasks(status, sort).stream()
                .map(TaskResponse::from)
                .toList();
    }

    @PutMapping(value = "/{id}/approve", consumes = "application/json", produces = "application/json")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public TaskResponse approveTask(@PathVariable Long id, @Valid @RequestBody ApprovalRequest request) {
        return TaskResponse.from(taskService.reviewTask(id, request.getStatus()));
    }
}
