package com.lifeos.service;

import com.lifeos.model.Goal;
import com.lifeos.repository.GoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GoalService {

    private final GoalRepository repo;

    public GoalService(GoalRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Goal> getAllGoals(String filter) {
        if ("completed".equalsIgnoreCase(filter)) {
            return repo.findByCompletedOrderByTargetDateAscCreatedAtDesc(true);
        }
        if ("inprogress".equalsIgnoreCase(filter)) {
            return repo.findByCompletedOrderByTargetDateAscCreatedAtDesc(false);
        }
        return repo.findAllByOrderByCompletedAscTargetDateAscCreatedAtDesc();
    }

    public Goal createGoal(String title, String description, String category,
                           LocalDate targetDate, int progressPercent) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Goal title must not be empty.");
        }
        int clamped = Math.max(0, Math.min(100, progressPercent));
        Goal g = new Goal();
        g.setTitle(title.trim());
        g.setDescription(description != null ? description.trim() : null);
        g.setCategory(category != null ? category.trim() : null);
        g.setTargetDate(targetDate);
        g.setProgressPercent(clamped);
        g.setCompleted(clamped == 100);
        return repo.save(g);
    }

    public Optional<Goal> updateProgress(Long id, int progressPercent) {
        if (id == null) return Optional.empty();
        return repo.findById(id).map(g -> {
            int clamped = Math.max(0, Math.min(100, progressPercent));
            g.setProgressPercent(clamped);
            g.setCompleted(clamped == 100);
            return repo.save(g);
        });
    }

    public boolean deleteGoal(Long id) {
        if (id == null || !repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public long countAll() { return repo.count(); }

    @Transactional(readOnly = true)
    public long countCompleted() { return repo.countByCompleted(true); }

    @Transactional(readOnly = true)
    public long countInProgress() { return repo.countByCompleted(false); }
}
