package com.lifeos.config;

import com.lifeos.model.UserProfile;
import com.lifeos.service.UserProfileService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserProfileService userProfileService;

    public GlobalModelAdvice(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @ModelAttribute("userName")
    public String userName() {
        return userProfileService.getOrCreateProfile().getDisplayName();
    }

    @ModelAttribute("workspaceTitle")
    public String workspaceTitle() {
        return userProfileService.getOrCreateProfile().getWorkspaceTitle();
    }

    @ModelAttribute("userProfile")
    public UserProfile userProfile() {
        return userProfileService.getOrCreateProfile();
    }

    @ModelAttribute("appName")
    public String appName() {
        return "LifeOS";
    }

    @ModelAttribute("formattedDate")
    public String formattedDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
    }
}
