package com.example.taskapp.service;

import com.example.taskapp.dto.TaskRequest;
import com.example.taskapp.model.Priority;
import com.example.taskapp.model.Task;
import com.example.taskapp.model.TaskStatus;
import com.example.taskapp.model.User;
import com.example.taskapp.repository.TaskRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    public TaskService(TaskRepository taskRepository, UserService userService, NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Task createTask(TaskRequest request) {
        User assignedUser = userService.getById(request.getAssignedUserId());

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setTaskDateTime(request.getTaskDateTime());
        task.setAssignedUser(assignedUser);
        task.setCreatedDate(LocalDateTime.now());
        task.setStatus(TaskStatus.PENDING);

        Task savedTask = taskRepository.save(task);
        notificationService.notifyTaskCreated(savedTask);
        return savedTask;
    }

    @Transactional(readOnly = true)
    public List<Task> listTasks(TaskStatus status, String sortBy) {
        List<Task> tasks = status == null ? taskRepository.findAll() : taskRepository.findByStatus(status);
        Comparator<Task> comparator = "priority".equalsIgnoreCase(sortBy)
                ? Comparator.comparing((Task task) -> priorityRank(task.getPriority())).reversed()
                .thenComparing(Task::getTaskDateTime)
                : Comparator.comparing(Task::getTaskDateTime)
                .thenComparing((Task task) -> priorityRank(task.getPriority())).reversed();
        return tasks.stream()
                .sorted(comparator)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Task> listTasksForExport() {
        return taskRepository.findAll(Sort.by(Sort.Direction.ASC, "taskDateTime"));
    }

    @Transactional
    public Task reviewTask(Long taskId, TaskStatus status) {
        if (status == TaskStatus.PENDING) {
            throw new IllegalArgumentException("Pending is not a valid review decision");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        task.setStatus(status);

        Task savedTask = taskRepository.save(task);
        notificationService.notifyTaskUpdated(savedTask);
        return savedTask;
    }

    @Transactional(readOnly = true)
    public Task getTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
    }

    private int priorityRank(Priority priority) {
        return switch (priority) {
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
        };
    }
}
