package com.lifeos.config;

import com.lifeos.model.Space;
import com.lifeos.model.UserProfile;
import com.lifeos.service.SpaceService;
import com.lifeos.service.UserProfileService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserProfileService userProfileService;
    private final SpaceService spaceService;

    public GlobalModelAdvice(UserProfileService userProfileService, SpaceService spaceService) {
        this.userProfileService = userProfileService;
        this.spaceService = spaceService;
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

    @ModelAttribute("userSpaces")
    public List<Space> userSpaces() {
        return spaceService.getAllSpaces();
    }

    @ModelAttribute("spaceColors")
    public List<SpaceService.SpaceColor> spaceColors() {
        return SpaceService.ALLOWED_COLORS;
    }
}
