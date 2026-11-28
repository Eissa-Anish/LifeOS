package com.lifeos.service;

import com.lifeos.model.Task;
import com.lifeos.model.TaskPriority;
import com.lifeos.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service layer encapsulating business logic and persistence for Planner tasks.
 */
@Service
@Transactional
public class TaskService {

    private static final int MAX_TITLE_LENGTH = 150;

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> getTasks(String filter) {
        if ("pending".equalsIgnoreCase(filter)) {
            return taskRepository.findByCompletedOrderByDueDateAscCreatedAtDesc(false);
        }
        if ("completed".equalsIgnoreCase(filter)) {
            return taskRepository.findByCompletedOrderByDueDateAscCreatedAtDesc(true);
        }
        return taskRepository.findAllByOrderByCompletedAscDueDateAscCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return taskRepository.count();
    }

    @Transactional(readOnly = true)
    public long countPending() {
        return taskRepository.countByCompleted(false);
    }

    @Transactional(readOnly = true)
    public long countCompleted() {
        return taskRepository.countByCompleted(true);
    }

    public Task createTask(String title, String description, LocalDate dueDate, TaskPriority priority) {
        String normalizedTitle = validateAndNormalizeTitle(title);
        String normalizedDescription = normalizeDescription(description);
        TaskPriority resolvedPriority = priority != null ? priority : TaskPriority.MEDIUM;

        Task task = new Task(normalizedTitle, normalizedDescription, dueDate, resolvedPriority);
        return taskRepository.save(task);
    }

    public Optional<Task> updateTask(Long id, String title, String description, LocalDate dueDate, TaskPriority priority) {
        if (id == null) {
            return Optional.empty();
        }
        Optional<Task> existing = taskRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        String normalizedTitle = validateAndNormalizeTitle(title);
        String normalizedDescription = normalizeDescription(description);
        TaskPriority resolvedPriority = priority != null ? priority : TaskPriority.MEDIUM;

        Task task = existing.get();
        task.setTitle(normalizedTitle);
        task.setDescription(normalizedDescription);
        task.setDueDate(dueDate);
        task.setPriority(resolvedPriority);
        return Optional.of(taskRepository.save(task));
    }

    public Optional<Task> toggleTaskCompletion(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        Optional<Task> existing = taskRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Task task = existing.get();
        task.setCompleted(!task.isCompleted());
        return Optional.of(taskRepository.save(task));
    }

    public boolean deleteTask(Long id) {
        if (id == null || !taskRepository.existsById(id)) {
            return false;
        }
        taskRepository.deleteById(id);
        return true;
    }

    private String validateAndNormalizeTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title must not be empty.");
        }
        String trimmed = title.trim();
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Task title must not exceed " + MAX_TITLE_LENGTH + " characters.");
        }
        return trimmed;
    }

    private String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }
        String trimmed = description.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
