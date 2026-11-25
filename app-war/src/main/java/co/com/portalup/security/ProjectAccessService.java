package co.com.portalup.security;

import co.com.portalup.dto.ProjectComposeResponse;
import co.com.portalup.exception.ProjectAccessDeniedException;
import co.com.portalup.exception.SecurityUnavailableException;
import co.com.portalup.repository.ProjectQueryRepository;
import co.com.portalup.service.ProjectQueryService;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Seguridad por proyecto: qué proyectos ve y ejecuta el usuario en "Consultas". Un proyecto es visible si está ACTIVE,
 * tiene consultas ACTIVE y una fila ACTIVE de tbl_icn_project_principals con el usuario (USER) o uno de sus grupos
 * (GROUP), con los mismos nombres y la misma normalización que DesignerAccessService (UserIdentity). Sin filas nadie lo
 * ve; los diseñadores no tienen excepción. El filtro va en el SQL y no hay caché. Si falla la base de datos o la
 * identidad, SecurityUnavailableException (503): nunca se permite por error.
 */
@Service
public class ProjectAccessService {

    private static final Log LOG = LogFactory.getLog(ProjectAccessService.class);

    /** Para que IN nunca quede vacío: normalize recorta los espacios, así que ningún nombre guardado es "\n". */
    private static final String NO_MATCH = "\n";

    private final ProjectQueryRepository projectQueryRepository;
    private final ProjectQueryService projectQueryService;
    private final UserGroupsProvider userGroupsProvider;
    private final boolean enabled;

    public ProjectAccessService(ProjectQueryRepository projectQueryRepository, ProjectQueryService projectQueryService,
                                UserGroupsProvider userGroupsProvider,
                                @Value("${dq.security.designer-check:true}") boolean enabled) {
        this.projectQueryRepository = projectQueryRepository;
        this.projectQueryService = projectQueryService;
        this.userGroupsProvider = userGroupsProvider;
        this.enabled = enabled;
    }

    /** Proyectos que el usuario ve en "Consultas", con sus consultas activas. */
    public List<ProjectComposeResponse> listAccessibleProjects() {
        return find(null);
    }

    /** ProjectAccessDeniedException si el usuario no ve el proyecto (o no existe, o no tiene consultas activas). */
    public void checkAccess(Long projectId) {
        if (find(projectId).isEmpty()) {
            throw new ProjectAccessDeniedException("El usuario no tiene acceso al proyecto " + projectId);
        }
    }

    private List<ProjectComposeResponse> find(Long projectId) {
        if (!enabled) {
            // Perfil local (sin WebSphere ni usuario): como el diseñador, todo abierto.
            List<ProjectComposeResponse> all = new ArrayList<>();
            for (ProjectComposeResponse project : projectQueryService.findAllComposed()) {
                if (projectId == null || projectId.equals(project.getId())) {
                    all.add(project);
                }
            }
            return all;
        }
        UserIdentity identity;
        List<ProjectComposeResponse> projects;
        try {
            identity = userGroupsProvider.currentIdentity();
            projects = ProjectQueryService.compose(projectQueryRepository.findAccessibleComposed(projectId,
                    normalized(identity.userNames()), normalized(identity.groupNames())));
        } catch (Exception e) {
            throw new SecurityUnavailableException("No se pudo verificar el acceso a los proyectos", e);
        }
        LOG.info("Proyectos visibles" + (projectId == null ? "" : " (proyecto " + projectId + ")") + ": "
                + ids(projects) + " usuario=" + identity.userNames() + " grupos=" + identity.groupNames());
        return projects;
    }

    static List<String> normalized(List<String> names) {
        List<String> result = new ArrayList<>();
        for (String name : names) {
            String value = UserIdentity.normalize(name);
            if (value != null && !value.isEmpty() && !result.contains(value)) {
                result.add(value);
            }
        }
        if (result.isEmpty()) {
            result.add(NO_MATCH);
        }
        return result;
    }

    private static List<Long> ids(List<ProjectComposeResponse> projects) {
        List<Long> ids = new ArrayList<>();
        for (ProjectComposeResponse project : projects) {
            ids.add(project.getId());
        }
        return ids;
    }
}
