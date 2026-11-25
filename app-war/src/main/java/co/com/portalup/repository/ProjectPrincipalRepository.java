package co.com.portalup.repository;

import co.com.portalup.entity.ProjectPrincipalEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectPrincipalRepository extends JpaRepository<ProjectPrincipalEntity, Long> {

    List<ProjectPrincipalEntity> findByProjectIdOrderByTypeAscDisplayNameAsc(Long projectId);

    @Modifying
    @Query("DELETE FROM ProjectPrincipalEntity pp WHERE pp.projectId = :projectId")
    void deleteByProjectId(@Param("projectId") Long projectId);
}
