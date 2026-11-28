package com.lifeos.service;

import com.lifeos.model.Habit;
import com.lifeos.repository.HabitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class HabitService {

    private final HabitRepository repo;

    public HabitService(HabitRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Habit> getAllHabits() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    public Habit createHabit(String name, String category) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Habit name must not be empty.");
        }
        Habit h = new Habit(name.trim(), category != null ? category.trim() : null);
        return repo.save(h);
    }

    public Optional<Habit> checkInToday(Long id) {
        if (id == null) return Optional.empty();
        return repo.findById(id).map(h -> {
            if (h.isCompletedToday()) return h; // already checked in
            h.setLastCompletedDate(LocalDate.now());
            h.setCurrentStreak(h.getCurrentStreak() + 1);
            if (h.getCurrentStreak() > h.getBestStreak()) {
                h.setBestStreak(h.getCurrentStreak());
            }
            return repo.save(h);
        });
    }

    public boolean deleteHabit(Long id) {
        if (id == null || !repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public long countCheckedInToday() {
        return repo.countByLastCompletedDate(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return repo.count();
    }
}
