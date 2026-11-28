package com.lifeos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String displayName = "Eissa";

    @Column(nullable = false, length = 150)
    private String workspaceTitle = "Personal Workspace";

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public UserProfile() {}

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getWorkspaceTitle() { return workspaceTitle; }
    public void setWorkspaceTitle(String workspaceTitle) { this.workspaceTitle = workspaceTitle; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
