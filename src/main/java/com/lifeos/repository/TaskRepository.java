package com.lifeos.repository;

import com.lifeos.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Task} persistence.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findAllByOrderByCompletedAscDueDateAscCreatedAtDesc();

    List<Task> findByCompletedOrderByDueDateAscCreatedAtDesc(boolean completed);

    long countByCompleted(boolean completed);
}
