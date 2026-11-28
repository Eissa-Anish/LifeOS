package com.lifeos.service;

import com.lifeos.model.WishlistItem;
import com.lifeos.model.WishlistPriority;
import com.lifeos.repository.WishlistItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WishlistService {

    private final WishlistItemRepository repo;

    public WishlistService(WishlistItemRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<WishlistItem> getAllItems(String filter) {
        if ("purchased".equalsIgnoreCase(filter)) {
            return repo.findByPurchasedOrderByCreatedAtDesc(true);
        }
        if ("pending".equalsIgnoreCase(filter)) {
            return repo.findByPurchasedOrderByCreatedAtDesc(false);
        }
        return repo.findAllByOrderByPurchasedAscCreatedAtDesc();
    }

    public WishlistItem createItem(String name, String category, BigDecimal estimatedPrice,
                                   WishlistPriority priority, String notes) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name must not be empty.");
        }
        WishlistItem item = new WishlistItem();
        item.setName(name.trim());
        item.setCategory(category != null ? category.trim() : null);
        item.setEstimatedPrice(estimatedPrice);
        item.setPriority(priority != null ? priority : WishlistPriority.MEDIUM);
        item.setNotes(notes != null ? notes.trim() : null);
        return repo.save(item);
    }

    public Optional<WishlistItem> togglePurchased(Long id) {
        if (id == null) return Optional.empty();
        return repo.findById(id).map(item -> {
            item.setPurchased(!item.isPurchased());
            return repo.save(item);
        });
    }

    public boolean deleteItem(Long id) {
        if (id == null || !repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public long countAll() { return repo.count(); }

    @Transactional(readOnly = true)
    public long countPurchased() { return repo.countByPurchased(true); }

    @Transactional(readOnly = true)
    public long countPending() { return repo.countByPurchased(false); }
}
