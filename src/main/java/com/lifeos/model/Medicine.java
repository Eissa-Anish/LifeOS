package com.lifeos.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "medicines")
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100)
    private String dosage;

    @Column(name = "schedule_times", nullable = false, length = 100)
    private String scheduleTimes;

    @Enumerated(EnumType.STRING)
    @Column(name = "food_instruction", nullable = false, length = 20)
    private FoodInstruction foodInstruction = FoodInstruction.ANYTIME;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(nullable = false)
    private boolean active = true;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Medicine() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.foodInstruction == null) {
            this.foodInstruction = FoodInstruction.ANYTIME;
        }
        if (this.startDate == null) {
            this.startDate = LocalDate.now();
        }
    }

    @Transient
    public int getScheduleCount() {
        if (scheduleTimes == null || scheduleTimes.isBlank()) {
            return 0;
        }
        return (int) java.util.Arrays.stream(scheduleTimes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .count();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getScheduleTimes() { return scheduleTimes; }
    public void setScheduleTimes(String scheduleTimes) { this.scheduleTimes = scheduleTimes; }

    public FoodInstruction getFoodInstruction() { return foodInstruction; }
    public void setFoodInstruction(FoodInstruction foodInstruction) { this.foodInstruction = foodInstruction; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
