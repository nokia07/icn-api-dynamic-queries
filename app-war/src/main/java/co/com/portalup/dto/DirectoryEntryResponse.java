package co.com.portalup.dto;

import co.com.portalup.entity.PrincipalType;

/** Usuario o grupo del directorio de WebSphere: name es lo que se guarda en tbl_icn_project_principals. */
public class DirectoryEntryResponse {

    private final PrincipalType type;
    private final String name;
    private final String displayName;

    public DirectoryEntryResponse(PrincipalType type, String name, String displayName) {
        this.type = type;
        this.name = name;
        this.displayName = displayName;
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
}
