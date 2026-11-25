package co.com.portalup.service;

import co.com.portalup.dto.ProjectPrincipalRequest;
import co.com.portalup.dto.ProjectPrincipalResponse;
import co.com.portalup.entity.ProjectPrincipalEntity;
import co.com.portalup.entity.ProjectPrincipalStatus;
import co.com.portalup.exception.ProjectNotFoundException;
import co.com.portalup.repository.ProjectPrincipalRepository;
import co.com.portalup.repository.ProjectRepository;
import co.com.portalup.security.UserIdentity;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Grupos y usuarios de un proyecto (tbl_icn_project_principals), administrados desde el diseñador. */
@Service
public class ProjectPrincipalService {

    private final ProjectPrincipalRepository projectPrincipalRepository;
    private final ProjectRepository projectRepository;

    public ProjectPrincipalService(ProjectPrincipalRepository projectPrincipalRepository,
                                   ProjectRepository projectRepository) {
        this.projectPrincipalRepository = projectPrincipalRepository;
        this.projectRepository = projectRepository;
    }

    public List<ProjectPrincipalResponse> findByProject(Long projectId) {
        checkProject(projectId);
        return projectPrincipalRepository.findByProjectIdOrderByTypeAscDisplayNameAsc(projectId).stream()
                .map(ProjectPrincipalResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Reemplaza la lista del proyecto en una transacción. Los nombres se guardan normalizados (como se comparan) y una
     * misma pareja tipo-nombre repetida queda una sola vez (la última).
     */
    @Transactional
    public List<ProjectPrincipalResponse> replace(Long projectId, List<ProjectPrincipalRequest> principals,
                                                  String user) {
        checkProject(projectId);
        Map<String, ProjectPrincipalEntity> unique = new LinkedHashMap<>();
        for (ProjectPrincipalRequest request : principals) {
            ProjectPrincipalEntity entity = new ProjectPrincipalEntity();
            entity.setProjectId(projectId);
            entity.setType(request.getType());
            entity.setName(UserIdentity.normalize(request.getName()));
            String displayName = request.getDisplayName() == null ? "" : request.getDisplayName().trim();
            entity.setDisplayName(displayName.isEmpty() ? null : displayName);
            entity.setStatus(request.getStatus() == null ? ProjectPrincipalStatus.ACTIVE : request.getStatus());
            entity.setCreatedBy(user);
            unique.put(entity.getType() + "|" + entity.getName(), entity);
        }
        projectPrincipalRepository.deleteByProjectId(projectId);
        // Antes de insertar: si no, la unicidad (prj_id, ppr_type, ppr_name) chocaría con las filas por borrar.
        projectPrincipalRepository.flush();
        List<ProjectPrincipalResponse> saved = new ArrayList<>();
        for (ProjectPrincipalEntity entity : projectPrincipalRepository.saveAll(unique.values())) {
            saved.add(ProjectPrincipalResponse.from(entity));
        }
        return saved;
    }

    private void checkProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }
    }
}
