package com.example.taskapp.config;

import com.example.taskapp.model.Priority;
import com.example.taskapp.model.Role;
import com.example.taskapp.model.Task;
import com.example.taskapp.model.TaskStatus;
import com.example.taskapp.model.User;
import com.example.taskapp.repository.TaskRepository;
import com.example.taskapp.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository, TaskRepository taskRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User admin = new User("Alicia Admin", "admin", passwordEncoder.encode("admin123"), Role.ADMIN);
            User manager = new User("Marta Manager", "manager", passwordEncoder.encode("manager123"), Role.MANAGER);
            User analyst = new User("Uma User", "user", passwordEncoder.encode("user123"), Role.USER);

            userRepository.saveAll(List.of(admin, manager, analyst));

            Task pendingTask = new Task();
            pendingTask.setTitle("Client onboarding session");
            pendingTask.setDescription("Schedule the kickoff booking with the new enterprise account.");
            pendingTask.setPriority(Priority.HIGH);
            pendingTask.setStatus(TaskStatus.PENDING);
            pendingTask.setTaskDateTime(LocalDateTime.now().plusDays(1));
            pendingTask.setCreatedDate(LocalDateTime.now().minusHours(2));
            pendingTask.setAssignedUser(analyst);

            Task approvedTask = new Task();
            approvedTask.setTitle("Quarterly budget review");
            approvedTask.setDescription("Review cost center submissions and finalize approvals.");
            approvedTask.setPriority(Priority.MEDIUM);
            approvedTask.setStatus(TaskStatus.APPROVED);
            approvedTask.setTaskDateTime(LocalDateTime.now().plusDays(3));
            approvedTask.setCreatedDate(LocalDateTime.now().minusDays(1));
            approvedTask.setAssignedUser(manager);

            Task rejectedTask = new Task();
            rejectedTask.setTitle("Weekend maintenance booking");
            rejectedTask.setDescription("Reserve downtime slot for legacy reporting service.");
            rejectedTask.setPriority(Priority.LOW);
            rejectedTask.setStatus(TaskStatus.REJECTED);
            rejectedTask.setTaskDateTime(LocalDateTime.now().plusDays(5));
            rejectedTask.setCreatedDate(LocalDateTime.now().minusDays(2));
            rejectedTask.setAssignedUser(analyst);

            taskRepository.saveAll(List.of(pendingTask, approvedTask, rejectedTask));
        };
    }
}
