package com.lifeos.repository;

import com.lifeos.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findAllByOrderByActiveDescCreatedAtDesc();
    List<Medicine> findByActiveTrueOrderByCreatedAtDesc();
}
