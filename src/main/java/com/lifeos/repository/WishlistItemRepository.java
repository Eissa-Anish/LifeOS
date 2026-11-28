package com.lifeos.repository;

import com.lifeos.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findAllByOrderByPurchasedAscCreatedAtDesc();
    List<WishlistItem> findByPurchasedOrderByCreatedAtDesc(boolean purchased);
    long countByPurchased(boolean purchased);
}
