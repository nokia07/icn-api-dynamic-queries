package co.com.portalup.dto;

import co.com.portalup.entity.PrincipalType;
import co.com.portalup.entity.ProjectPrincipalStatus;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** Un grupo o usuario del proyecto, como lo devolvió GET /api/v1/directory/search (o el GET de principals). */
public class ProjectPrincipalRequest {

    @NotNull(message = "El tipo es obligatorio (USER o GROUP)")
    private PrincipalType type;

    @NotBlank(message = "El nombre del usuario o grupo es obligatorio")
    @Size(max = 1024, message = "El nombre del usuario o grupo no puede superar los 1024 caracteres")
    private String name;

    @Size(max = 256, message = "El nombre visible no puede superar los 256 caracteres")
    private String displayName;

    /** Sin status queda ACTIVE. */
    private ProjectPrincipalStatus status;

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
}
