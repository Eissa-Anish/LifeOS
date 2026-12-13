package com.lifeos.controller;

import com.lifeos.model.Space;
import com.lifeos.model.SpaceItem;
import com.lifeos.service.SpaceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/spaces")
public class SpaceController {

    private final SpaceService spaceService;

    public SpaceController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @PostMapping
    public String createSpace(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "accentColor", required = false) String accentColor,
            @RequestParam(value = "description", required = false) String description,
            RedirectAttributes ra) {
        try {
            Space created = spaceService.createSpace(name, accentColor, description);
            ra.addFlashAttribute("successMessage", "Space \"" + created.getName() + "\" created.");
            return "redirect:/spaces/" + created.getId();
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/{id}")
    public String viewSpace(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Space> spaceOpt = spaceService.getSpace(id);
        if (spaceOpt.isEmpty()) {
            ra.addFlashAttribute("errorMessage", "Space not found.");
            return "redirect:/dashboard";
        }

        Space space = spaceOpt.get();
        List<SpaceItem> items = spaceService.getItems(id);
        long doneCount = items.stream().filter(SpaceItem::isDone).count();

        model.addAttribute("activePage", "space-" + space.getId());
        model.addAttribute("pageTitle", space.getName());
        model.addAttribute("space", space);
        model.addAttribute("items", items);
        model.addAttribute("totalItems", items.size());
        model.addAttribute("doneItems", doneCount);
        return "space";
    }

    @PostMapping("/{id}/update")
    public String updateSpace(
            @PathVariable Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "accentColor", required = false) String accentColor,
            @RequestParam(value = "description", required = false) String description,
            RedirectAttributes ra) {
        try {
            Optional<Space> updated = spaceService.updateSpace(id, name, accentColor, description);
            if (updated.isPresent()) {
                ra.addFlashAttribute("successMessage", "Space updated.");
                return "redirect:/spaces/" + id;
            }
            ra.addFlashAttribute("errorMessage", "Space not found.");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/spaces/" + id;
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteSpace(@PathVariable Long id, RedirectAttributes ra) {
        if (spaceService.deleteSpace(id)) {
            ra.addFlashAttribute("successMessage", "Space and all its items deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Space not found.");
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/{id}/items")
    public String createItem(
            @PathVariable Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "content", required = false) String content,
            RedirectAttributes ra) {
        try {
            Optional<SpaceItem> created = spaceService.createItem(id, title, content);
            if (created.isPresent()) {
                ra.addFlashAttribute("successMessage", "Item added.");
                return "redirect:/spaces/" + id;
            }
            ra.addFlashAttribute("errorMessage", "Space not found.");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/spaces/" + id;
        }
    }

    @PostMapping("/{id}/items/{itemId}/update")
    public String updateItem(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "content", required = false) String content,
            RedirectAttributes ra) {
        try {
            Optional<SpaceItem> updated = spaceService.updateItem(id, itemId, title, content);
            if (updated.isPresent()) {
                ra.addFlashAttribute("successMessage", "Item updated.");
            } else {
                ra.addFlashAttribute("errorMessage", "Item not found in this space.");
            }
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/spaces/" + id;
    }

    @PostMapping("/{id}/items/{itemId}/toggle")
    public String toggleItem(
            @PathVariable Long id,
            @PathVariable Long itemId,
            RedirectAttributes ra) {
        spaceService.toggleItemDone(id, itemId).ifPresentOrElse(
                item -> ra.addFlashAttribute("successMessage",
                        "Item marked as " + (item.isDone() ? "done." : "not done.")),
                () -> ra.addFlashAttribute("errorMessage", "Item not found in this space.")
        );
        return "redirect:/spaces/" + id;
    }

    @PostMapping("/{id}/items/{itemId}/delete")
    public String deleteItem(
            @PathVariable Long id,
            @PathVariable Long itemId,
            RedirectAttributes ra) {
        if (spaceService.deleteItem(id, itemId)) {
            ra.addFlashAttribute("successMessage", "Item deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Item not found in this space.");
        }
        return "redirect:/spaces/" + id;
    }
}
