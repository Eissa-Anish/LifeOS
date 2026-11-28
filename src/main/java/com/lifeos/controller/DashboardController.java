package com.lifeos.controller;

import com.lifeos.service.AppointmentService;
import com.lifeos.service.FinanceService;
import com.lifeos.service.GoalService;
import com.lifeos.service.HabitService;
import com.lifeos.service.MedicineService;
import com.lifeos.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
public class DashboardController {

    private final TaskService taskService;
    private final HabitService habitService;
    private final FinanceService financeService;
    private final GoalService goalService;
    private final MedicineService medicineService;
    private final AppointmentService appointmentService;

    public DashboardController(TaskService taskService, HabitService habitService,
                               FinanceService financeService, GoalService goalService,
                               MedicineService medicineService, AppointmentService appointmentService) {
        this.taskService = taskService;
        this.habitService = habitService;
        this.financeService = financeService;
        this.goalService = goalService;
        this.medicineService = medicineService;
        this.appointmentService = appointmentService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        List<MedicineService.TodayDoseView> todayDoses =
                medicineService.getTodaySchedule(LocalDate.now(), LocalTime.now());
        long dosesTakenToday = todayDoses.stream().filter(d -> "TAKEN".equals(d.status())).count();

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("taskPendingCount", taskService.countPending());
        model.addAttribute("habitsCheckedInToday", habitService.countCheckedInToday());
        model.addAttribute("netBalance", financeService.calculateNetBalance());
        model.addAttribute("goalsInProgress", goalService.countInProgress());
        model.addAttribute("dosesTakenToday", dosesTakenToday);
        model.addAttribute("dosesTotalToday", todayDoses.size());
        model.addAttribute("upcomingAppointmentsCount", appointmentService.countUpcomingScheduled());
        return "dashboard";
    }
}
