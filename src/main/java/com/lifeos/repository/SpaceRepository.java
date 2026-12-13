package com.lifeos.repository;

import com.lifeos.model.Space;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpaceRepository extends JpaRepository<Space, Long> {
    List<Space> findAllByOrderByCreatedAtAsc();
}
