package com.lifeos.controller;

import com.lifeos.service.HabitService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @GetMapping
    public String habits(Model model) {
        model.addAttribute("activePage", "habits");
        model.addAttribute("pageTitle", "Habit Tracker");
        model.addAttribute("habits", habitService.getAllHabits());
        model.addAttribute("totalHabits", habitService.countAll());
        model.addAttribute("checkedInToday", habitService.countCheckedInToday());
        return "habits";
    }

    @PostMapping
    public String createHabit(@RequestParam("name") String name,
                               @RequestParam(value = "category", required = false) String category,
                               RedirectAttributes ra) {
        try {
            habitService.createHabit(name, category);
            ra.addFlashAttribute("successMessage", "Habit \"" + name.trim() + "\" created.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/habits";
    }

    @PostMapping("/{id}/checkin")
    public String checkIn(@PathVariable Long id, RedirectAttributes ra) {
        habitService.checkInToday(id).ifPresentOrElse(
            h -> {
                if (h.getLastCompletedDate() != null &&
                    h.getLastCompletedDate().equals(java.time.LocalDate.now()) &&
                    h.getCurrentStreak() > 0) {
                    ra.addFlashAttribute("successMessage",
                        "✅ \"" + h.getName() + "\" checked in! Streak: " + h.getCurrentStreak() + " days.");
                }
            },
            () -> ra.addFlashAttribute("errorMessage", "Habit not found.")
        );
        return "redirect:/habits";
    }

    @PostMapping("/{id}/delete")
    public String deleteHabit(@PathVariable Long id, RedirectAttributes ra) {
        if (habitService.deleteHabit(id)) {
            ra.addFlashAttribute("successMessage", "Habit deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Habit not found.");
        }
        return "redirect:/habits";
    }
}
