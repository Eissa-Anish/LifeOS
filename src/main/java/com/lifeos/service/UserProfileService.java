package com.lifeos.service;

import com.lifeos.model.UserProfile;
import com.lifeos.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserProfileService {

    private final UserProfileRepository repo;

    public UserProfileService(UserProfileRepository repo) {
        this.repo = repo;
    }

    public UserProfile getOrCreateProfile() {
        return repo.findById(1L).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setDisplayName("Eissa");
            p.setWorkspaceTitle("Personal Workspace");
            return repo.save(p);
        });
    }

    public UserProfile updateProfile(String displayName, String workspaceTitle) {
        UserProfile p = getOrCreateProfile();
        if (displayName != null && !displayName.trim().isEmpty()) {
            p.setDisplayName(displayName.trim());
        }
        if (workspaceTitle != null && !workspaceTitle.trim().isEmpty()) {
            p.setWorkspaceTitle(workspaceTitle.trim());
        }
        return repo.save(p);
    }
}
