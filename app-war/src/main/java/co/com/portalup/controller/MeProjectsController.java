package co.com.portalup.controller;

import co.com.portalup.dto.ProjectComposeResponse;
import co.com.portalup.security.ProjectAccessService;
import java.util.List;
import javax.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lo que el usuario puede usar en "Consultas" (ProjectAccessService); abierto a cualquier usuario autenticado. Los
 * diseñadores usan /project-query-compose, que no filtra.
 */
@Validated
@RestController
@RequestMapping("/api/v1/me/projects")
public class MeProjectsController {

    private final ProjectAccessService projectAccessService;

    public MeProjectsController(ProjectAccessService projectAccessService) {
        this.projectAccessService = projectAccessService;
    }

    /** Como /project-query-compose, solo con los proyectos visibles y sus consultas activas. */
    @GetMapping
    public ResponseEntity<List<ProjectComposeResponse>> findAll() {
        return ResponseEntity.ok(projectAccessService.listAccessibleProjects());
    }

    /** 204 si el usuario puede ejecutar el proyecto, 403 si no; lo consulta el plug-in de ICN antes de ejecutar. */
    @GetMapping("/{id}/access")
    public ResponseEntity<Void> access(
            @PathVariable @Positive(message = "El id del proyecto debe ser un número positivo") Long id) {
        projectAccessService.checkAccess(id);
        return ResponseEntity.noContent().build();
    }
}
