package com.lifeos.controller;

import com.lifeos.model.Task;
import com.lifeos.model.TaskPriority;
import com.lifeos.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Controller handling all Planner & Task Management routes.
 */
@Controller
@RequestMapping("/planner")
public class PlannerController {

    private final TaskService taskService;

    public PlannerController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public String viewPlanner(@RequestParam(name = "filter", defaultValue = "all") String filter, Model model) {
        String normalizedFilter = normalizeFilter(filter);

        model.addAttribute("activePage", "planner");
        model.addAttribute("pageTitle", "Planner & Tasks");

        model.addAttribute("tasks", taskService.getTasks(normalizedFilter));
        model.addAttribute("activeFilter", normalizedFilter);
        model.addAttribute("totalCount", taskService.countAll());
        model.addAttribute("pendingCount", taskService.countPending());
        model.addAttribute("completedCount", taskService.countCompleted());
        model.addAttribute("priorities", TaskPriority.values());

        return "planner";
    }

    @PostMapping("/tasks")
    public String createTask(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "dueDate", required = false) String dueDateStr,
            @RequestParam(name = "priority", required = false) String priorityStr,
            @RequestParam(name = "filter", defaultValue = "all") String filter,
            RedirectAttributes redirectAttributes) {
        try {
            LocalDate dueDate = parseDueDate(dueDateStr);
            TaskPriority priority = parsePriority(priorityStr);
            taskService.createTask(title, description, dueDate, priority);
            redirectAttributes.addFlashAttribute("successMessage", "Task added successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return buildRedirectUrl(filter);
    }

    @PostMapping("/tasks/{id}/update")
    public String updateTask(
            @PathVariable Long id,
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "dueDate", required = false) String dueDateStr,
            @RequestParam(name = "priority", required = false) String priorityStr,
            @RequestParam(name = "filter", defaultValue = "all") String filter,
            RedirectAttributes redirectAttributes) {
        try {
            LocalDate dueDate = parseDueDate(dueDateStr);
            TaskPriority priority = parsePriority(priorityStr);
            Optional<Task> updated = taskService.updateTask(id, title, description, dueDate, priority);
            if (updated.isPresent()) {
                redirectAttributes.addFlashAttribute("successMessage", "Task updated successfully.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Task not found (ID: " + id + ").");
            }
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return buildRedirectUrl(filter);
    }

    @PostMapping("/tasks/{id}/toggle")
    public String toggleTask(
            @PathVariable Long id,
            @RequestParam(name = "filter", defaultValue = "all") String filter,
            RedirectAttributes redirectAttributes) {
        Optional<Task> toggled = taskService.toggleTaskCompletion(id);
        if (toggled.isPresent()) {
            String state = toggled.get().isCompleted() ? "completed" : "pending";
            redirectAttributes.addFlashAttribute("successMessage", "Task marked as " + state + ".");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Task not found (ID: " + id + ").");
        }

        return buildRedirectUrl(filter);
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(
            @PathVariable Long id,
            @RequestParam(name = "filter", defaultValue = "all") String filter,
            RedirectAttributes redirectAttributes) {
        boolean deleted = taskService.deleteTask(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("successMessage", "Task deleted.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Task not found (ID: " + id + ").");
        }

        return buildRedirectUrl(filter);
    }

    private LocalDate parseDueDate(String dueDateStr) {
        if (dueDateStr == null || dueDateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dueDateStr.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid due date format. Please select a valid date (YYYY-MM-DD).");
        }
    }

    private TaskPriority parsePriority(String priorityStr) {
        if (priorityStr == null || priorityStr.trim().isEmpty()) {
            return TaskPriority.MEDIUM;
        }
        try {
            return TaskPriority.valueOf(priorityStr.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid priority selected. Choose Low, Medium, or High.");
        }
    }

    private String normalizeFilter(String filter) {
        if ("pending".equalsIgnoreCase(filter)) {
            return "pending";
        }
        if ("completed".equalsIgnoreCase(filter)) {
            return "completed";
        }
        return "all";
    }

    private String buildRedirectUrl(String filter) {
        String normalized = normalizeFilter(filter);
        return "all".equals(normalized) ? "redirect:/planner" : "redirect:/planner?filter=" + normalized;
    }
}
