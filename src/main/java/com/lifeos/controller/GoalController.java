package com.lifeos.controller;

import com.lifeos.service.GoalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public String goals(@RequestParam(value = "filter", defaultValue = "all") String filter,
                        Model model) {
        model.addAttribute("activePage", "goals");
        model.addAttribute("pageTitle", "Goals & Milestones");
        model.addAttribute("goals", goalService.getAllGoals(filter));
        model.addAttribute("currentFilter", filter);
        model.addAttribute("totalGoals", goalService.countAll());
        model.addAttribute("completedGoals", goalService.countCompleted());
        model.addAttribute("inProgressGoals", goalService.countInProgress());
        return "goals";
    }

    @PostMapping
    public String createGoal(@RequestParam("title") String title,
                              @RequestParam(value = "description", required = false) String description,
                              @RequestParam(value = "category", required = false) String category,
                              @RequestParam(value = "targetDate", required = false) String dateStr,
                              @RequestParam(value = "progressPercent", defaultValue = "0") int progressPercent,
                              RedirectAttributes ra) {
        try {
            LocalDate targetDate = (dateStr != null && !dateStr.isEmpty()) ? LocalDate.parse(dateStr) : null;
            goalService.createGoal(title, description, category, targetDate, progressPercent);
            ra.addFlashAttribute("successMessage", "Goal created successfully.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/goals";
    }

    @PostMapping("/{id}/progress")
    public String updateProgress(@PathVariable Long id,
                                 @RequestParam("progressPercent") int progressPercent,
                                 RedirectAttributes ra) {
        goalService.updateProgress(id, progressPercent).ifPresentOrElse(
            g -> ra.addFlashAttribute("successMessage",
                "Progress updated to " + g.getProgressPercent() + "%."),
            () -> ra.addFlashAttribute("errorMessage", "Goal not found.")
        );
        return "redirect:/goals";
    }

    @PostMapping("/{id}/delete")
    public String deleteGoal(@PathVariable Long id, RedirectAttributes ra) {
        if (goalService.deleteGoal(id)) {
            ra.addFlashAttribute("successMessage", "Goal deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Goal not found.");
        }
        return "redirect:/goals";
    }
}
