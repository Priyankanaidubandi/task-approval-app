package com.example.taskapp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.taskapp.dto.TaskRequest;
import com.example.taskapp.model.Priority;
import com.example.taskapp.model.Role;
import com.example.taskapp.model.Task;
import com.example.taskapp.model.TaskStatus;
import com.example.taskapp.model.User;
import com.example.taskapp.repository.TaskRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TaskService taskService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Uma User", "user", "encoded-password", Role.USER);
    }

    @Test
    void createTaskShouldPersistPendingTaskAndNotify() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Planning workshop");
        request.setDescription("Book the conference room and confirm attendees.");
        request.setPriority(Priority.HIGH);
        request.setTaskDateTime(LocalDateTime.now().plusDays(2));
        request.setAssignedUserId(7L);

        when(userService.getById(7L)).thenReturn(user);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task result = taskService.createTask(request);

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(taskCaptor.capture());
        verify(notificationService).notifyTaskCreated(result);

        Task savedTask = taskCaptor.getValue();
        assertThat(savedTask.getTitle()).isEqualTo("Planning workshop");
        assertThat(savedTask.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(savedTask.getAssignedUser()).isEqualTo(user);
        assertThat(result.getCreatedDate()).isNotNull();
    }

    @Test
    void reviewTaskShouldRejectPendingAsReviewDecision() {
        assertThatThrownBy(() -> taskService.reviewTask(1L, TaskStatus.PENDING))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not a valid review decision");

        verify(taskRepository, never()).findById(any());
    }

    @Test
    void reviewTaskShouldUpdateStatusAndNotify() {
        Task task = new Task();
        task.setTitle("Vendor contract review");
        task.setStatus(TaskStatus.PENDING);
        task.setAssignedUser(user);
        task.setPriority(Priority.MEDIUM);
        task.setTaskDateTime(LocalDateTime.now().plusDays(1));
        task.setCreatedDate(LocalDateTime.now());

        when(taskRepository.findById(12L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.reviewTask(12L, TaskStatus.APPROVED);

        assertThat(result.getStatus()).isEqualTo(TaskStatus.APPROVED);
        verify(notificationService).notifyTaskUpdated(task);
    }

    @Test
    void listTasksShouldSortByPriorityWhenRequested() {
        Task low = buildTask("Low", Priority.LOW, LocalDateTime.now().plusDays(3));
        Task high = buildTask("High", Priority.HIGH, LocalDateTime.now().plusDays(2));
        Task medium = buildTask("Medium", Priority.MEDIUM, LocalDateTime.now().plusDays(1));

        when(taskRepository.findAll()).thenReturn(List.of(low, high, medium));

        List<Task> tasks = taskService.listTasks(null, "priority");

        assertThat(tasks).extracting(Task::getTitle).containsExactly("High", "Medium", "Low");
    }

    private Task buildTask(String title, Priority priority, LocalDateTime taskDateTime) {
        Task task = new Task();
        task.setTitle(title);
        task.setPriority(priority);
        task.setStatus(TaskStatus.PENDING);
        task.setTaskDateTime(taskDateTime);
        task.setCreatedDate(LocalDateTime.now());
        task.setAssignedUser(user);
        return task;
    }
}
