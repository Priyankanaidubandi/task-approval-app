package com.example.taskapp.repository;

import com.example.taskapp.model.Task;
import com.example.taskapp.model.TaskStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Override
    @EntityGraph(attributePaths = "assignedUser")
    List<Task> findAll();

    @Override
    @EntityGraph(attributePaths = "assignedUser")
    List<Task> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "assignedUser")
    Optional<Task> findById(Long id);

    @EntityGraph(attributePaths = "assignedUser")
    List<Task> findByStatus(TaskStatus status);
}
