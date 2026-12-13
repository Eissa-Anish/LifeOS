package com.lifeos.service;

import com.lifeos.model.Space;
import com.lifeos.model.SpaceItem;
import com.lifeos.repository.SpaceItemRepository;
import com.lifeos.repository.SpaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional
public class SpaceService {

    public static final int MAX_NAME_LENGTH = 40;
    public static final int MAX_DESCRIPTION_LENGTH = 200;
    public static final int MAX_ITEM_TITLE_LENGTH = 150;

    public record SpaceColor(String hex, String label) {}

    public static final List<SpaceColor> ALLOWED_COLORS = List.of(
            new SpaceColor("#D6EBFF", "Sky Blue"),
            new SpaceColor("#C7F2E3", "Mint Green"),
            new SpaceColor("#FCE3C8", "Peach"),
            new SpaceColor("#F9D5D8", "Blush Pink"),
            new SpaceColor("#E2D9FF", "Lavender"),
            new SpaceColor("#FDF0C2", "Butter Yellow")
    );

    private final SpaceRepository spaceRepository;
    private final SpaceItemRepository spaceItemRepository;

    public SpaceService(SpaceRepository spaceRepository, SpaceItemRepository spaceItemRepository) {
        this.spaceRepository = spaceRepository;
        this.spaceItemRepository = spaceItemRepository;
    }

    @Transactional(readOnly = true)
    public List<Space> getAllSpaces() {
        return spaceRepository.findAllByOrderByCreatedAtAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Space> getSpace(Long id) {
        if (id == null) return Optional.empty();
        return spaceRepository.findById(id);
    }

    public Space createSpace(String name, String accentColor, String description) {
        String validName = validateName(name);
        String validColor = validateColor(accentColor);
        String validDesc = normalizeDescription(description);

        Space space = new Space();
        space.setName(validName);
        space.setAccentColor(validColor);
        space.setDescription(validDesc);
        return spaceRepository.save(space);
    }

    public Optional<Space> updateSpace(Long id, String name, String accentColor, String description) {
        if (id == null) return Optional.empty();
        Optional<Space> existing = spaceRepository.findById(id);
        if (existing.isEmpty()) return Optional.empty();

        String validName = validateName(name);
        String validColor = validateColor(accentColor);
        String validDesc = normalizeDescription(description);

        Space space = existing.get();
        space.setName(validName);
        space.setAccentColor(validColor);
        space.setDescription(validDesc);
        return Optional.of(spaceRepository.save(space));
    }

    public boolean deleteSpace(Long id) {
        if (id == null || !spaceRepository.existsById(id)) {
            return false;
        }
        spaceItemRepository.deleteBySpaceId(id);
        spaceRepository.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public List<SpaceItem> getItems(Long spaceId) {
        if (spaceId == null) return List.of();
        return spaceItemRepository.findBySpaceIdOrderByDoneAscCreatedAtDesc(spaceId);
    }

    public Optional<SpaceItem> createItem(Long spaceId, String title, String content) {
        if (spaceId == null) return Optional.empty();
        Optional<Space> spaceOpt = spaceRepository.findById(spaceId);
        if (spaceOpt.isEmpty()) return Optional.empty();

        String validTitle = validateItemTitle(title);
        String validContent = normalizeOptionalText(content);

        SpaceItem item = new SpaceItem();
        item.setSpace(spaceOpt.get());
        item.setTitle(validTitle);
        item.setContent(validContent);
        item.setDone(false);
        return Optional.of(spaceItemRepository.save(item));
    }

    public Optional<SpaceItem> updateItem(Long spaceId, Long itemId, String title, String content) {
        if (spaceId == null || itemId == null) return Optional.empty();
        Optional<SpaceItem> existing = spaceItemRepository.findByIdAndSpaceId(itemId, spaceId);
        if (existing.isEmpty()) return Optional.empty();

        String validTitle = validateItemTitle(title);
        String validContent = normalizeOptionalText(content);

        SpaceItem item = existing.get();
        item.setTitle(validTitle);
        item.setContent(validContent);
        return Optional.of(spaceItemRepository.save(item));
    }

    public Optional<SpaceItem> toggleItemDone(Long spaceId, Long itemId) {
        if (spaceId == null || itemId == null) return Optional.empty();
        return spaceItemRepository.findByIdAndSpaceId(itemId, spaceId).map(item -> {
            item.setDone(!item.isDone());
            return spaceItemRepository.save(item);
        });
    }

    public boolean deleteItem(Long spaceId, Long itemId) {
        if (spaceId == null || itemId == null) return false;
        Optional<SpaceItem> existing = spaceItemRepository.findByIdAndSpaceId(itemId, spaceId);
        if (existing.isEmpty()) return false;
        spaceItemRepository.delete(existing.get());
        return true;
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Space name must not be empty.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Space name must not exceed " + MAX_NAME_LENGTH + " characters.");
        }
        return trimmed;
    }

    private String validateColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a valid accent colour.");
        }
        String normalized = color.trim().toUpperCase(Locale.ROOT);
        for (SpaceColor allowed : ALLOWED_COLORS) {
            if (allowed.hex().equalsIgnoreCase(normalized)) {
                return allowed.hex();
            }
        }
        throw new IllegalArgumentException("Invalid accent colour selected.");
    }

    private String normalizeDescription(String description) {
        if (description == null) return null;
        String trimmed = description.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        return trimmed;
    }

    private String validateItemTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Item title must not be empty.");
        }
        String trimmed = title.trim();
        if (trimmed.length() > MAX_ITEM_TITLE_LENGTH) {
            throw new IllegalArgumentException("Item title must not exceed " + MAX_ITEM_TITLE_LENGTH + " characters.");
        }
        return trimmed;
    }

    private String normalizeOptionalText(String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
