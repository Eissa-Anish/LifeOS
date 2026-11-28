package com.lifeos.controller;

import com.lifeos.model.AppointmentStatus;
import com.lifeos.model.DoseStatus;
import com.lifeos.model.FoodInstruction;
import com.lifeos.service.AppointmentService;
import com.lifeos.service.MedicineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequestMapping("/health")
public class HealthController {

    private final MedicineService medicineService;
    private final AppointmentService appointmentService;

    public HealthController(MedicineService medicineService, AppointmentService appointmentService) {
        this.medicineService = medicineService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String health(Model model) {
        List<MedicineService.TodayDoseView> todaySchedule =
                medicineService.getTodaySchedule(LocalDate.now(), LocalTime.now());

        long dueNowCount = todaySchedule.stream().filter(MedicineService.TodayDoseView::dueNow).count();
        long takenTodayCount = todaySchedule.stream().filter(d -> "TAKEN".equals(d.status())).count();

        model.addAttribute("activePage", "health");
        model.addAttribute("pageTitle", "Health & Wellness");
        model.addAttribute("todaySchedule", todaySchedule);
        model.addAttribute("dueNowCount", dueNowCount);
        model.addAttribute("takenTodayCount", takenTodayCount);
        model.addAttribute("totalTodayCount", todaySchedule.size());
        model.addAttribute("activeMedicinesCount", medicineService.countActiveMedicines());
        model.addAttribute("medicines", medicineService.getAllMedicines());
        model.addAttribute("recentLogs", medicineService.getRecentDoseLogs());
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        model.addAttribute("upcomingAppointmentsCount", appointmentService.countUpcomingScheduled());
        model.addAttribute("foodInstructions", FoodInstruction.values());
        model.addAttribute("appointmentStatuses", AppointmentStatus.values());
        model.addAttribute("todayDate", LocalDate.now().toString());
        return "health";
    }

    @PostMapping("/medicines")
    public String createMedicine(
            @RequestParam("name") String name,
            @RequestParam(value = "dosage", required = false) String dosage,
            @RequestParam("scheduleTimes") String scheduleTimes,
            @RequestParam(value = "foodInstruction", defaultValue = "ANYTIME") FoodInstruction foodInstruction,
            @RequestParam(value = "startDate", required = false) String startDateStr,
            @RequestParam(value = "endDate", required = false) String endDateStr,
            @RequestParam(value = "notes", required = false) String notes,
            RedirectAttributes ra) {
        try {
            LocalDate startDate = (startDateStr != null && !startDateStr.isBlank())
                    ? LocalDate.parse(startDateStr.trim()) : LocalDate.now();
            LocalDate endDate = (endDateStr != null && !endDateStr.isBlank())
                    ? LocalDate.parse(endDateStr.trim()) : null;
            medicineService.createMedicine(name, dosage, scheduleTimes, foodInstruction, startDate, endDate, notes);
            ra.addFlashAttribute("successMessage", "Medicine \"" + name.trim() + "\" added.");
        } catch (DateTimeParseException e) {
            ra.addFlashAttribute("errorMessage", "Invalid date format. Please select a valid date.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/health";
    }

    @PostMapping("/medicines/{id}/toggle")
    public String toggleMedicine(@PathVariable Long id, RedirectAttributes ra) {
        medicineService.toggleActive(id).ifPresentOrElse(
                med -> ra.addFlashAttribute("successMessage",
                        "\"" + med.getName() + "\" " + (med.isActive() ? "resumed." : "paused.")),
                () -> ra.addFlashAttribute("errorMessage", "Medicine not found.")
        );
        return "redirect:/health";
    }

    @PostMapping("/medicines/{id}/delete")
    public String deleteMedicine(@PathVariable Long id, RedirectAttributes ra) {
        if (medicineService.deleteMedicine(id)) {
            ra.addFlashAttribute("successMessage", "Medicine and its dose history deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Medicine not found.");
        }
        return "redirect:/health";
    }

    @PostMapping("/doses/log")
    public String logDose(
            @RequestParam("medicineId") Long medicineId,
            @RequestParam("scheduledTime") String scheduledTimeStr,
            @RequestParam("status") DoseStatus status,
            RedirectAttributes ra) {
        try {
            LocalTime scheduledTime = LocalTime.parse(scheduledTimeStr.trim());
            medicineService.logDose(medicineId, scheduledTime, status).ifPresentOrElse(
                    log -> ra.addFlashAttribute("successMessage",
                            "\"" + log.getMedicine().getName() + "\" (" + scheduledTimeStr + ") marked as " + status.getDisplayName() + "."),
                    () -> ra.addFlashAttribute("errorMessage", "Medicine not found.")
            );
        } catch (DateTimeParseException e) {
            ra.addFlashAttribute("errorMessage", "Invalid scheduled time.");
        }
        return "redirect:/health";
    }

    @PostMapping("/appointments")
    public String createAppointment(
            @RequestParam("doctorName") String doctorName,
            @RequestParam(value = "specialty", required = false) String specialty,
            @RequestParam("appointmentDateTime") String dateTimeStr,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "notes", required = false) String notes,
            RedirectAttributes ra) {
        try {
            LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr.trim());
            appointmentService.createAppointment(doctorName, specialty, dateTime, location, notes);
            ra.addFlashAttribute("successMessage", "Appointment with \"" + doctorName.trim() + "\" scheduled.");
        } catch (DateTimeParseException e) {
            ra.addFlashAttribute("errorMessage", "Invalid appointment date and time.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/health";
    }

    @PostMapping("/appointments/{id}/status")
    public String updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam("status") AppointmentStatus status,
            RedirectAttributes ra) {
        appointmentService.updateStatus(id, status).ifPresentOrElse(
                appt -> ra.addFlashAttribute("successMessage",
                        "Appointment updated to " + status.getDisplayName() + "."),
                () -> ra.addFlashAttribute("errorMessage", "Appointment not found.")
        );
        return "redirect:/health";
    }

    @PostMapping("/appointments/{id}/delete")
    public String deleteAppointment(@PathVariable Long id, RedirectAttributes ra) {
        if (appointmentService.deleteAppointment(id)) {
            ra.addFlashAttribute("successMessage", "Appointment deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Appointment not found.");
        }
        return "redirect:/health";
    }
}
