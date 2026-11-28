package com.lifeos.repository;

import com.lifeos.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface HabitRepository extends JpaRepository<Habit, Long> {
    List<Habit> findAllByOrderByCreatedAtDesc();
    long countByLastCompletedDate(LocalDate date);
}
