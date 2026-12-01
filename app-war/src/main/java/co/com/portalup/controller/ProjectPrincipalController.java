package co.com.portalup.controller;

import co.com.portalup.dto.ProjectPrincipalResponse;
import co.com.portalup.dto.ProjectPrincipalsRequest;
import co.com.portalup.service.ProjectPrincipalService;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Grupos y usuarios que ven cada proyecto en "Consultas"; solo diseñadores (DesignerAccessInterceptor). */
@Validated
@RestController
@RequestMapping("/api/v1/project/{id}/principals")
public class ProjectPrincipalController {

    private static final String INVALID_ID = "El id del proyecto debe ser un número positivo";

    private final ProjectPrincipalService projectPrincipalService;

    public ProjectPrincipalController(ProjectPrincipalService projectPrincipalService) {
        this.projectPrincipalService = projectPrincipalService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectPrincipalResponse>> findAll(
            @PathVariable @Positive(message = INVALID_ID) Long id) {
        return ResponseEntity.ok(projectPrincipalService.findByProject(id));
    }

    @PutMapping
    public ResponseEntity<List<ProjectPrincipalResponse>> replace(
            @PathVariable @Positive(message = INVALID_ID) Long id,
            @Valid @RequestBody ProjectPrincipalsRequest request, HttpServletRequest servletRequest) {
        return ResponseEntity.ok(projectPrincipalService.replace(id, request.getPrincipals(),
                servletRequest.getRemoteUser()));
    }
}
