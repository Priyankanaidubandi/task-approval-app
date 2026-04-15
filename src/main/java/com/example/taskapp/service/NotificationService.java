package com.example.taskapp.service;

import com.example.taskapp.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

    public void notifyTaskCreated(Task task) {
        LOGGER.info("Notification: task '{}' created for {}", task.getTitle(), task.getAssignedUser().getName());
    }

    public void notifyTaskUpdated(Task task) {
        LOGGER.info("Notification: task '{}' marked as {}", task.getTitle(), task.getStatus());
    }
}
