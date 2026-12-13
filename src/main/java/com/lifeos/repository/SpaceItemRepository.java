package com.lifeos.repository;

import com.lifeos.model.SpaceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpaceItemRepository extends JpaRepository<SpaceItem, Long> {
    List<SpaceItem> findBySpaceIdOrderByDoneAscCreatedAtDesc(Long spaceId);
    Optional<SpaceItem> findByIdAndSpaceId(Long id, Long spaceId);
    void deleteBySpaceId(Long spaceId);
}
