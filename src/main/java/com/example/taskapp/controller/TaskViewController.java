package com.example.taskapp.controller;

import com.example.taskapp.dto.TaskRequest;
import com.example.taskapp.model.Priority;
import com.example.taskapp.model.Role;
import com.example.taskapp.model.TaskStatus;
import com.example.taskapp.model.User;
import com.example.taskapp.service.DashboardService;
import com.example.taskapp.service.TaskService;
import com.example.taskapp.service.UserService;
import jakarta.validation.Valid;
import java.io.PrintWriter;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class TaskViewController {

    private final TaskService taskService;
    private final UserService userService;
    private final DashboardService dashboardService;

    public TaskViewController(TaskService taskService, UserService userService, DashboardService dashboardService) {
        this.taskService = taskService;
        this.userService = userService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) TaskStatus status,
                            @RequestParam(defaultValue = "date") String sort,
                            Model model,
                            Principal principal) {
        model.addAttribute("username", principal.getName());
        model.addAttribute("counts", dashboardService.getStatusCounts());
        model.addAttribute("tasks", taskService.listTasks(status, sort));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedSort", sort);
        model.addAttribute("calendarTasks", taskService.listTasks(null, "date"));
        return "dashboard";
    }

    @GetMapping("/tasks/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("taskRequest")) {
            model.addAttribute("taskRequest", new TaskRequest());
        }
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("users", userService.findAllUsers());
        return "task-form";
    }

    @PostMapping(value = "/tasks", consumes = "application/x-www-form-urlencoded")
    public String createTask(@Valid @ModelAttribute("taskRequest") TaskRequest taskRequest,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("users", userService.findAllUsers());
            return "task-form";
        }

        taskService.createTask(taskRequest);
        return "redirect:/?created";
    }

    @PostMapping("/tasks/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public String reviewTask(@PathVariable Long id, @RequestParam TaskStatus status) {
        taskService.reviewTask(id, status);
        return "redirect:/?reviewed";
    }

    @GetMapping("/tasks/export")
    public void exportCsv(HttpServletResponse response) throws Exception {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=tasks.csv");

        List<com.example.taskapp.model.Task> tasks = taskService.listTasksForExport();
        try (PrintWriter writer = response.getWriter()) {
            writer.println("Id,Title,Description,Status,Priority,TaskDateTime,AssignedUser,CreatedDate");
            for (com.example.taskapp.model.Task task : tasks) {
                writer.printf("%d,%s,%s,%s,%s,%s,%s,%s%n",
                        task.getId(),
                        csvEscape(task.getTitle()),
                        csvEscape(task.getDescription()),
                        task.getStatus(),
                        task.getPriority(),
                        formatDateTime(task.getTaskDateTime()),
                        csvEscape(task.getAssignedUser().getName()),
                        formatDateTime(task.getCreatedDate()));
            }
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleValidationError(IllegalArgumentException exception, Model model) {
        model.addAttribute("errorMessage", exception.getMessage());
        model.addAttribute("counts", dashboardService.getStatusCounts());
        model.addAttribute("tasks", taskService.listTasks(null, "date"));
        model.addAttribute("selectedSort", "date");
        model.addAttribute("calendarTasks", taskService.listTasks(null, "date"));
        return "dashboard";
    }

    @ModelAttribute("roles")
    public Role[] roles() {
        return Role.values();
    }

    @ModelAttribute("managedUsers")
    public List<User> managedUsers() {
        return userService.findAllUsers();
    }

    private String formatDateTime(LocalDateTime value) {
        return value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private String csvEscape(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
