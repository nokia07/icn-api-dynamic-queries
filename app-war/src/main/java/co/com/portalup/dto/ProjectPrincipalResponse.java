package co.com.portalup.dto;

import co.com.portalup.entity.PrincipalType;
import co.com.portalup.entity.ProjectPrincipalEntity;
import co.com.portalup.entity.ProjectPrincipalStatus;
import java.time.LocalDateTime;

public class ProjectPrincipalResponse {

    private final Long id;
    private final Long projectId;
    private final PrincipalType type;
    private final String name;
    private final String displayName;
    private final ProjectPrincipalStatus status;
    private final LocalDateTime createdAt;
    private final String createdBy;

    public ProjectPrincipalResponse(Long id, Long projectId, PrincipalType type, String name, String displayName,
                                    ProjectPrincipalStatus status, LocalDateTime createdAt, String createdBy) {
        this.id = id;
        this.projectId = projectId;
        this.type = type;
        this.name = name;
        this.displayName = displayName;
        this.status = status;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }

    public static ProjectPrincipalResponse from(ProjectPrincipalEntity entity) {
        return new ProjectPrincipalResponse(entity.getId(), entity.getProjectId(), entity.getType(), entity.getName(),
                entity.getDisplayName(), entity.getStatus(), entity.getCreatedAt(), entity.getCreatedBy());
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public PrincipalType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ProjectPrincipalStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}
