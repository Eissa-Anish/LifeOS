package com.lifeos.repository;

import com.lifeos.model.MedicineDoseLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface MedicineDoseLogRepository extends JpaRepository<MedicineDoseLog, Long> {
    List<MedicineDoseLog> findByDoseDateOrderByScheduledTimeAsc(LocalDate doseDate);
    List<MedicineDoseLog> findTop50ByOrderByDoseDateDescScheduledTimeDescLoggedAtDesc();
    Optional<MedicineDoseLog> findByMedicineIdAndDoseDateAndScheduledTime(
            Long medicineId, LocalDate doseDate, LocalTime scheduledTime);
    void deleteByMedicineId(Long medicineId);
}
