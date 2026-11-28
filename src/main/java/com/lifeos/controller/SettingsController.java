package com.lifeos.controller;

import com.lifeos.model.UserProfile;
import com.lifeos.service.UserProfileService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/settings")
public class SettingsController {

    private final UserProfileService userProfileService;

    public SettingsController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping
    public String settings(Model model) {
        model.addAttribute("activePage", "settings");
        model.addAttribute("pageTitle", "Settings & Preferences");
        model.addAttribute("profile", userProfileService.getOrCreateProfile());
        return "settings";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam("displayName") String displayName,
                                @RequestParam("workspaceTitle") String workspaceTitle,
                                RedirectAttributes ra) {
        try {
            userProfileService.updateProfile(displayName, workspaceTitle);
            ra.addFlashAttribute("successMessage", "Profile updated successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Failed to update profile: " + e.getMessage());
        }
        return "redirect:/settings";
    }
}
