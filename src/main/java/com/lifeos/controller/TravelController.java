package com.lifeos.controller;

import com.lifeos.model.TripStatus;
import com.lifeos.service.TravelService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/travel")
public class TravelController {

    private final TravelService travelService;

    public TravelController(TravelService travelService) {
        this.travelService = travelService;
    }

    @GetMapping
    public String travel(Model model) {
        model.addAttribute("activePage", "travel");
        model.addAttribute("pageTitle", "Travel & Exploration");
        model.addAttribute("trips", travelService.getAllTrips());
        model.addAttribute("tripStatuses", TripStatus.values());
        return "travel";
    }

    @PostMapping
    public String createTrip(@RequestParam("destination") String destination,
                              @RequestParam(value = "startDate", required = false) String startStr,
                              @RequestParam(value = "endDate", required = false) String endStr,
                              @RequestParam(value = "budget", required = false) String budgetStr,
                              @RequestParam(value = "status", defaultValue = "PLANNED") TripStatus status,
                              @RequestParam(value = "notes", required = false) String notes,
                              RedirectAttributes ra) {
        try {
            LocalDate startDate = (startStr != null && !startStr.isEmpty()) ? LocalDate.parse(startStr) : null;
            LocalDate endDate = (endStr != null && !endStr.isEmpty()) ? LocalDate.parse(endStr) : null;
            BigDecimal budget = (budgetStr != null && !budgetStr.trim().isEmpty())
                ? new BigDecimal(budgetStr.trim()) : null;
            travelService.createTrip(destination, startDate, endDate, budget, status, notes);
            ra.addFlashAttribute("successMessage", "Trip to \"" + destination.trim() + "\" added.");
        } catch (NumberFormatException e) {
            ra.addFlashAttribute("errorMessage", "Invalid budget amount.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/travel";
    }

    @PostMapping("/{id}/delete")
    public String deleteTrip(@PathVariable Long id, RedirectAttributes ra) {
        if (travelService.deleteTrip(id)) {
            ra.addFlashAttribute("successMessage", "Trip deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Trip not found.");
        }
        return "redirect:/travel";
    }
}
