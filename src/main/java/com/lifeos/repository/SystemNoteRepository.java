package com.lifeos.repository;

import com.lifeos.model.SystemNote;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link SystemNote}.
 */
public interface SystemNoteRepository extends JpaRepository<SystemNote, Long> {
}
