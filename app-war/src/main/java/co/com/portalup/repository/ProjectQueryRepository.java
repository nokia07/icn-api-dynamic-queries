package co.com.portalup.repository;

import co.com.portalup.entity.ProjectQueryEntity;
import co.com.portalup.entity.ProjectQueryStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectQueryRepository extends JpaRepository<ProjectQueryEntity, Long> {

    boolean existsByProjectId(Long projectId);

    boolean existsByQueryId(Long queryId);

    boolean existsByProjectIdAndQueryId(Long projectId, Long queryId);

    boolean existsByProjectIdAndQueryIdAndIdNot(Long projectId, Long queryId, Long id);

    /** Cada filtro en null se ignora, así que sin filtros devuelve todas las asociaciones. */
    @Query("SELECT pq FROM ProjectQueryEntity pq"
            + " WHERE (:projectId IS NULL OR pq.projectId = :projectId)"
            + " AND (:queryId IS NULL OR pq.queryId = :queryId)"
            + " AND (:status IS NULL OR pq.status = :status)")
    List<ProjectQueryEntity> search(@Param("projectId") Long projectId,
                                    @Param("queryId") Long queryId,
                                    @Param("status") ProjectQueryStatus status);

    /**
     * Trae en una sola consulta cada asociación con su proyecto y su consulta, ordenadas por proyecto
     * y luego por asociación, para que el servicio agrupe sin consultas adicionales por proyecto.
     */
    @Query("SELECT new co.com.portalup.repository.ProjectQueryRow(pq, p, q)"
            + " FROM ProjectQueryEntity pq, ProjectEntity p, QueryEntity q"
            + " WHERE p.id = pq.projectId AND q.id = pq.queryId"
            + " ORDER BY p.id, pq.id")
    List<ProjectQueryRow> findAllComposed();

    /**
     * Como findAllComposed, pero solo lo que el usuario ve en "Consultas": proyecto, consulta y asociación ACTIVE, y el
     * proyecto con una fila ACTIVE de tbl_icn_project_principals con alguno de sus nombres (USER) o de sus grupos
     * (GROUP), ya normalizados. projectId en null: todos los proyectos. Ninguna lista puede ir vacía (Oracle no admite
     * IN ()): ProjectAccessService les agrega un valor que nunca coincide.
     */
    @Query("SELECT new co.com.portalup.repository.ProjectQueryRow(pq, p, q)"
            + " FROM ProjectQueryEntity pq, ProjectEntity p, QueryEntity q"
            + " WHERE p.id = pq.projectId AND q.id = pq.queryId"
            + " AND (:projectId IS NULL OR p.id = :projectId)"
            + " AND p.status = co.com.portalup.entity.ProjectStatus.ACTIVE"
            + " AND q.status = co.com.portalup.entity.QueryStatus.ACTIVE"
            + " AND pq.status = co.com.portalup.entity.ProjectQueryStatus.ACTIVE"
            + " AND EXISTS (SELECT pp.id FROM ProjectPrincipalEntity pp WHERE pp.projectId = p.id"
            + " AND pp.status = co.com.portalup.entity.ProjectPrincipalStatus.ACTIVE"
            + " AND ((pp.type = co.com.portalup.entity.PrincipalType.USER AND pp.name IN :userNames)"
            + " OR (pp.type = co.com.portalup.entity.PrincipalType.GROUP AND pp.name IN :groupNames)))"
            + " ORDER BY p.id, pq.id")
    List<ProjectQueryRow> findAccessibleComposed(@Param("projectId") Long projectId,
                                                 @Param("userNames") List<String> userNames,
                                                 @Param("groupNames") List<String> groupNames);
}
