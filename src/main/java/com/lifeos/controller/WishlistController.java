package com.lifeos.controller;

import com.lifeos.model.WishlistPriority;
import com.lifeos.service.WishlistService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public String wishlist(@RequestParam(value = "filter", defaultValue = "all") String filter,
                           Model model) {
        model.addAttribute("activePage", "wishlist");
        model.addAttribute("pageTitle", "Wishlist");
        model.addAttribute("items", wishlistService.getAllItems(filter));
        model.addAttribute("currentFilter", filter);
        model.addAttribute("totalItems", wishlistService.countAll());
        model.addAttribute("purchasedItems", wishlistService.countPurchased());
        model.addAttribute("pendingItems", wishlistService.countPending());
        model.addAttribute("priorities", WishlistPriority.values());
        return "wishlist";
    }

    @PostMapping
    public String createItem(@RequestParam("name") String name,
                              @RequestParam(value = "category", required = false) String category,
                              @RequestParam(value = "estimatedPrice", required = false) String priceStr,
                              @RequestParam(value = "priority", defaultValue = "MEDIUM") WishlistPriority priority,
                              @RequestParam(value = "notes", required = false) String notes,
                              RedirectAttributes ra) {
        try {
            BigDecimal price = (priceStr != null && !priceStr.trim().isEmpty())
                ? new BigDecimal(priceStr.trim()) : null;
            wishlistService.createItem(name, category, price, priority, notes);
            ra.addFlashAttribute("successMessage", "\"" + name.trim() + "\" added to wishlist.");
        } catch (NumberFormatException e) {
            ra.addFlashAttribute("errorMessage", "Invalid price. Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/wishlist";
    }

    @PostMapping("/{id}/toggle")
    public String togglePurchased(@PathVariable Long id, RedirectAttributes ra) {
        wishlistService.togglePurchased(id).ifPresentOrElse(
            item -> ra.addFlashAttribute("successMessage",
                "\"" + item.getName() + "\" marked as " + (item.isPurchased() ? "purchased" : "pending") + "."),
            () -> ra.addFlashAttribute("errorMessage", "Item not found.")
        );
        return "redirect:/wishlist";
    }

    @PostMapping("/{id}/delete")
    public String deleteItem(@PathVariable Long id, RedirectAttributes ra) {
        if (wishlistService.deleteItem(id)) {
            ra.addFlashAttribute("successMessage", "Item deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Item not found.");
        }
        return "redirect:/wishlist";
    }
}
