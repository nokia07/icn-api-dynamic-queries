package co.com.portalup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.com.portalup.dto.ProjectPrincipalRequest;
import co.com.portalup.dto.ProjectPrincipalResponse;
import co.com.portalup.entity.PrincipalType;
import co.com.portalup.entity.ProjectPrincipalEntity;
import co.com.portalup.entity.ProjectPrincipalStatus;
import co.com.portalup.exception.ProjectNotFoundException;
import co.com.portalup.repository.ProjectPrincipalRepository;
import co.com.portalup.repository.ProjectRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class ProjectPrincipalServiceTest {

    private final ProjectPrincipalRepository principals = mock(ProjectPrincipalRepository.class);
    private final ProjectRepository projects = mock(ProjectRepository.class);
    private final ProjectPrincipalService service = new ProjectPrincipalService(principals, projects);

    private static ProjectPrincipalRequest request(PrincipalType type, String name, String displayName) {
        ProjectPrincipalRequest request = new ProjectPrincipalRequest();
        request.setType(type);
        request.setName(name);
        request.setDisplayName(displayName);
        return request;
    }

    @Test
    @SuppressWarnings("unchecked")
    void replaceDeletesThenSavesNormalizedUniqueEntries() {
        when(projects.existsById(1L)).thenReturn(true);
        when(principals.saveAll(anyIterable())).thenAnswer(call -> new ArrayList<>((java.util.Collection<ProjectPrincipalEntity>) call.getArgument(0)));

        List<ProjectPrincipalResponse> saved = service.replace(1L, Arrays.asList(
                request(PrincipalType.GROUP, "CN=ECMConsGral, OU=Grupos,O=empresa", " ECMConsGral "),
                request(PrincipalType.GROUP, "cn=ecmconsgral,ou=grupos,o=empresa", "ECMConsGral"),
                request(PrincipalType.USER, "JPerez", "")), "admin");

        assertThat(saved).extracting(ProjectPrincipalResponse::getName)
                .containsExactly("cn=ecmconsgral,ou=grupos,o=empresa", "jperez");
        assertThat(saved).extracting(ProjectPrincipalResponse::getDisplayName).containsExactly("ECMConsGral", null);
        assertThat(saved).extracting(ProjectPrincipalResponse::getStatus)
                .containsOnly(ProjectPrincipalStatus.ACTIVE);
        assertThat(saved).extracting(ProjectPrincipalResponse::getCreatedBy).containsOnly("admin");
        InOrder order = inOrder(principals);
        order.verify(principals).deleteByProjectId(1L);
        order.verify(principals).flush();
        order.verify(principals).saveAll(anyIterable());
    }

    @Test
    void emptyListLeavesTheProjectWithoutPrincipals() {
        when(projects.existsById(1L)).thenReturn(true);
        when(principals.saveAll(anyIterable())).thenReturn(Collections.emptyList());

        assertThat(service.replace(1L, Collections.emptyList(), "admin")).isEmpty();
        verify(principals).deleteByProjectId(1L);
    }

    @Test
    void unknownProjectIs404() {
        when(projects.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> service.replace(9L, Collections.emptyList(), "admin"))
                .isInstanceOf(ProjectNotFoundException.class);
        assertThatThrownBy(() -> service.findByProject(9L)).isInstanceOf(ProjectNotFoundException.class);
        verify(principals, never()).deleteByProjectId(9L);
    }
}
