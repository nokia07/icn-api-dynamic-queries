package co.com.portalup.dto;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** Lista completa de grupos y usuarios de un proyecto: reemplaza la que tenga (PUT /project/{id}/principals). */
public class ProjectPrincipalsRequest {

    @NotNull(message = "La lista de grupos y usuarios es obligatoria (puede ir vacía)")
    @Size(max = 200, message = "Un proyecto admite hasta 200 grupos y usuarios")
    @Valid
    private List<ProjectPrincipalRequest> principals;

    public List<ProjectPrincipalRequest> getPrincipals() {
        return principals;
    }

    public void setPrincipals(List<ProjectPrincipalRequest> principals) {
        this.principals = principals;
    }
}
