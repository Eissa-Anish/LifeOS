package com.lifeos.service;

import com.lifeos.model.DoseStatus;
import com.lifeos.model.FoodInstruction;
import com.lifeos.model.Medicine;
import com.lifeos.model.MedicineDoseLog;
import com.lifeos.repository.MedicineDoseLogRepository;
import com.lifeos.repository.MedicineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

@Service
@Transactional
public class MedicineService {

    public static final int DUE_WINDOW_MINUTES = 30;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final MedicineRepository medicineRepository;
    private final MedicineDoseLogRepository doseLogRepository;

    public MedicineService(MedicineRepository medicineRepository,
                           MedicineDoseLogRepository doseLogRepository) {
        this.medicineRepository = medicineRepository;
        this.doseLogRepository = doseLogRepository;
    }

    public record TodayDoseView(
            Long medicineId,
            String medicineName,
            String dosage,
            FoodInstruction foodInstruction,
            LocalTime scheduledTime,
            String scheduledTimeFormatted,
            String status,       // PENDING, TAKEN, MISSED
            String dueState,     // TAKEN, MISSED, OVERDUE, DUE_NOW, UPCOMING
            boolean dueNow,
            boolean overdue
    ) {}

    @Transactional(readOnly = true)
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAllByOrderByActiveDescCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public long countActiveMedicines() {
        return medicineRepository.findByActiveTrueOrderByCreatedAtDesc().size();
    }

    @Transactional(readOnly = true)
    public List<MedicineDoseLog> getRecentDoseLogs() {
        return doseLogRepository.findTop50ByOrderByDoseDateDescScheduledTimeDescLoggedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<TodayDoseView> getTodaySchedule(LocalDate today, LocalTime now) {
        List<Medicine> activeMedicines = medicineRepository.findByActiveTrueOrderByCreatedAtDesc();
        List<MedicineDoseLog> todayLogs = doseLogRepository.findByDoseDateOrderByScheduledTimeAsc(today);

        Map<String, MedicineDoseLog> logMap = new LinkedHashMap<>();
        for (MedicineDoseLog log : todayLogs) {
            String key = log.getMedicine().getId() + "|" + log.getScheduledTime().format(TIME_FORMATTER);
            logMap.put(key, log);
        }

        List<TodayDoseView> schedule = new ArrayList<>();
        for (Medicine med : activeMedicines) {
            if (med.getStartDate() != null && today.isBefore(med.getStartDate())) {
                continue;
            }
            if (med.getEndDate() != null && today.isAfter(med.getEndDate())) {
                continue;
            }
            for (LocalTime slot : parseScheduleTimes(med.getScheduleTimes())) {
                String slotFormatted = slot.format(TIME_FORMATTER);
                String key = med.getId() + "|" + slotFormatted;
                MedicineDoseLog existingLog = logMap.get(key);

                String status;
                String dueState;
                boolean dueNow = false;
                boolean overdue = false;

                if (existingLog != null) {
                    status = existingLog.getStatus().name();
                    dueState = status;
                } else {
                    status = "PENDING";
                    LocalTime windowStart = slot.minusMinutes(DUE_WINDOW_MINUTES);
                    LocalTime windowEnd = slot.plusMinutes(DUE_WINDOW_MINUTES);
                    if (now.isAfter(windowEnd)) {
                        dueState = "OVERDUE";
                        dueNow = true;
                        overdue = true;
                    } else if (!now.isBefore(windowStart)) {
                        dueState = "DUE_NOW";
                        dueNow = true;
                    } else {
                        dueState = "UPCOMING";
                    }
                }

                schedule.add(new TodayDoseView(
                        med.getId(),
                        med.getName(),
                        med.getDosage(),
                        med.getFoodInstruction(),
                        slot,
                        slotFormatted,
                        status,
                        dueState,
                        dueNow,
                        overdue
                ));
            }
        }

        schedule.sort(Comparator.comparing(TodayDoseView::scheduledTime)
                .thenComparing(TodayDoseView::medicineName, String.CASE_INSENSITIVE_ORDER));
        return schedule;
    }

    public Medicine createMedicine(String name, String dosage, String scheduleTimesRaw,
                                   FoodInstruction foodInstruction, LocalDate startDate,
                                   LocalDate endDate, String notes) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine name must not be empty.");
        }
        String normalizedSchedule = validateAndNormalizeScheduleTimes(scheduleTimesRaw);
        LocalDate resolvedStart = startDate != null ? startDate : LocalDate.now();
        if (endDate != null && endDate.isBefore(resolvedStart)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        Medicine med = new Medicine();
        med.setName(name.trim());
        med.setDosage(dosage != null && !dosage.trim().isEmpty() ? dosage.trim() : null);
        med.setScheduleTimes(normalizedSchedule);
        med.setFoodInstruction(foodInstruction != null ? foodInstruction : FoodInstruction.ANYTIME);
        med.setStartDate(resolvedStart);
        med.setEndDate(endDate);
        med.setActive(true);
        med.setNotes(notes != null && !notes.trim().isEmpty() ? notes.trim() : null);
        return medicineRepository.save(med);
    }

    public Optional<Medicine> toggleActive(Long id) {
        if (id == null) return Optional.empty();
        return medicineRepository.findById(id).map(med -> {
            med.setActive(!med.isActive());
            return medicineRepository.save(med);
        });
    }

    public Optional<MedicineDoseLog> logDose(Long medicineId, LocalTime scheduledTime, DoseStatus status) {
        if (medicineId == null || scheduledTime == null || status == null) {
            return Optional.empty();
        }
        Optional<Medicine> medOpt = medicineRepository.findById(medicineId);
        if (medOpt.isEmpty()) {
            return Optional.empty();
        }

        LocalDate today = LocalDate.now();
        MedicineDoseLog log = doseLogRepository
                .findByMedicineIdAndDoseDateAndScheduledTime(medicineId, today, scheduledTime)
                .orElseGet(() -> {
                    MedicineDoseLog created = new MedicineDoseLog();
                    created.setMedicine(medOpt.get());
                    created.setDoseDate(today);
                    created.setScheduledTime(scheduledTime);
                    return created;
                });

        log.setStatus(status);
        return Optional.of(doseLogRepository.save(log));
    }

    public boolean deleteMedicine(Long id) {
        if (id == null || !medicineRepository.existsById(id)) {
            return false;
        }
        doseLogRepository.deleteByMedicineId(id);
        medicineRepository.deleteById(id);
        return true;
    }

    public String validateAndNormalizeScheduleTimes(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Please provide at least one schedule time in HH:mm format (e.g. 08:00, 20:00).");
        }
        TreeSet<LocalTime> uniqueTimes = new TreeSet<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;
            try {
                LocalTime parsed = LocalTime.parse(trimmed, TIME_FORMATTER);
                uniqueTimes.add(parsed);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid time \"" + trimmed + "\". Use 24-hour HH:mm format (e.g. 08:00, 20:30).");
            }
        }
        if (uniqueTimes.isEmpty()) {
            throw new IllegalArgumentException("Please provide at least one valid schedule time in HH:mm format.");
        }
        List<String> formatted = new ArrayList<>();
        for (LocalTime t : uniqueTimes) {
            formatted.add(t.format(TIME_FORMATTER));
        }
        return String.join(",", formatted);
    }

    private List<LocalTime> parseScheduleTimes(String scheduleTimes) {
        List<LocalTime> times = new ArrayList<>();
        if (scheduleTimes == null || scheduleTimes.isBlank()) {
            return times;
        }
        for (String part : scheduleTimes.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                try {
                    times.add(LocalTime.parse(trimmed, TIME_FORMATTER));
                } catch (DateTimeParseException ignored) {
                }
            }
        }
        return times;
    }
}
