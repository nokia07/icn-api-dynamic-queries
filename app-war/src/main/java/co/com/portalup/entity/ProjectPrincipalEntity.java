package co.com.portalup.entity;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.GenerationTime;

/**
 * Grupo o usuario que ve y ejecuta un proyecto en "Consultas" (docs/db/tbl_icn_project_principals.sql). name se guarda
 * normalizado (UserIdentity.normalize) para que ProjectQueryRepository.findAccessibleComposed compare en el SQL.
 */
@Entity
@Table(name = "tbl_icn_project_principals")
public class ProjectPrincipalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ppr_id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "prj_id", nullable = false)
    private Long projectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ppr_type", nullable = false, length = 10)
    private PrincipalType type;

    @Column(name = "ppr_name", nullable = false, length = 1024)
    private String name;

    @Column(name = "ppr_display_name", length = 256)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "ppr_status", nullable = false, length = 10)
    private ProjectPrincipalStatus status;

    @Generated(GenerationTime.INSERT)
    @Column(name = "ppr_created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "ppr_created_by", length = 256)
    private String createdBy;

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public PrincipalType getType() {
        return type;
    }

    public void setType(PrincipalType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public ProjectPrincipalStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectPrincipalStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}
