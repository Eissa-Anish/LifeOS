package com.lifeos.repository;

import com.lifeos.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findAllByOrderByCompletedAscTargetDateAscCreatedAtDesc();
    List<Goal> findByCompletedOrderByTargetDateAscCreatedAtDesc(boolean completed);
    long countByCompleted(boolean completed);
}
