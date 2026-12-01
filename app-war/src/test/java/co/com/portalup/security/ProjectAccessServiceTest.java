package co.com.portalup.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.com.portalup.dto.ProjectComposeResponse;
import co.com.portalup.entity.ProjectEntity;
import co.com.portalup.entity.ProjectQueryEntity;
import co.com.portalup.entity.QueryEntity;
import co.com.portalup.exception.ProjectAccessDeniedException;
import co.com.portalup.exception.SecurityUnavailableException;
import co.com.portalup.repository.ProjectQueryRepository;
import co.com.portalup.repository.ProjectQueryRow;
import co.com.portalup.service.ProjectQueryService;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.util.ReflectionTestUtils;

class ProjectAccessServiceTest {

    private final ProjectQueryRepository repository = mock(ProjectQueryRepository.class);
    private final ProjectQueryService projectQueryService = mock(ProjectQueryService.class);
    private final UserGroupsProvider provider = mock(UserGroupsProvider.class);
    private final ProjectAccessService service = new ProjectAccessService(repository, projectQueryService, provider, true);

    private static final UserIdentity JPEREZ = new UserIdentity(
            UserIdentity.Entry.parse("JPerez", "user:ldap/uid=JPerez, ou=usuarios,o=empresa"),
            Collections.singletonList(UserIdentity.Entry.parse(null, "group:ldap/cn=ECMConsGral,ou=grupos,o=empresa")));

    private static ProjectQueryRow row(long projectId, long queryId) {
        ProjectEntity project = new ProjectEntity();
        ReflectionTestUtils.setField(project, "id", projectId);
        QueryEntity query = new QueryEntity();
        ReflectionTestUtils.setField(query, "id", queryId);
        ProjectQueryEntity association = new ProjectQueryEntity();
        ReflectionTestUtils.setField(association, "id", projectId * 100 + queryId);
        return new ProjectQueryRow(association, project, query);
    }

    @Test
    void comparesTheUserAndGroupNamesNormalizedInTheQuery() throws Exception {
        when(provider.currentIdentity()).thenReturn(JPEREZ);
        when(repository.findAccessibleComposed(isNull(), anyList(), anyList()))
                .thenReturn(Arrays.asList(row(1, 10), row(1, 11), row(2, 20)));

        List<ProjectComposeResponse> projects = service.listAccessibleProjects();

        assertThat(projects).extracting(ProjectComposeResponse::getId).containsExactly(1L, 2L);
        assertThat(projects.get(0).getQueries()).hasSize(2);
        verify(repository).findAccessibleComposed(null,
                Arrays.asList("jperez", "uid=jperez,ou=usuarios,o=empresa"),
                Arrays.asList("cn=ecmconsgral,ou=grupos,o=empresa", "ecmconsgral"));
    }

    @Test
    void anonymousUserSeesNothingAndTheQueryNeverGetsAnEmptyInList() throws Exception {
        when(provider.currentIdentity()).thenReturn(UserIdentity.anonymous());
        when(repository.findAccessibleComposed(any(), anyList(), anyList())).thenReturn(Collections.emptyList());

        assertThat(service.listAccessibleProjects()).isEmpty();
        verify(repository).findAccessibleComposed(null, Collections.singletonList("\n"), Collections.singletonList("\n"));
    }

    @Test
    void checkAccessFiltersByProjectAndDeniesWhenNotVisible() throws Exception {
        when(provider.currentIdentity()).thenReturn(JPEREZ);
        when(repository.findAccessibleComposed(eq(1L), anyList(), anyList()))
                .thenReturn(Collections.singletonList(row(1, 10)));
        when(repository.findAccessibleComposed(eq(2L), anyList(), anyList())).thenReturn(Collections.emptyList());

        service.checkAccess(1L);
        assertThatThrownBy(() -> service.checkAccess(2L)).isInstanceOf(ProjectAccessDeniedException.class);
    }

    @Test
    void databaseOrIdentityFailureIsServiceUnavailableNeverAccess() throws Exception {
        when(provider.currentIdentity()).thenReturn(JPEREZ);
        when(repository.findAccessibleComposed(any(), anyList(), anyList()))
                .thenThrow(new DataAccessResourceFailureException("sin conexión"));
        assertThatThrownBy(service::listAccessibleProjects).isInstanceOf(SecurityUnavailableException.class);
        assertThatThrownBy(() -> service.checkAccess(1L)).isInstanceOf(SecurityUnavailableException.class);

        when(provider.currentIdentity()).thenThrow(new IllegalStateException("sin Subject"));
        assertThatThrownBy(service::listAccessibleProjects).isInstanceOf(SecurityUnavailableException.class);
    }

    @Test
    void withoutSecurityCheckEverythingIsOpenLikeTheDesigner() {
        ProjectAccessService open = new ProjectAccessService(repository, projectQueryService, provider, false);
        when(projectQueryService.findAllComposed()).thenReturn(Collections.singletonList(
                new ProjectComposeResponse(1L, "P", "D", null, null, Collections.emptyList())));

        assertThat(open.listAccessibleProjects()).hasSize(1);
        open.checkAccess(1L);
        assertThatThrownBy(() -> open.checkAccess(2L)).isInstanceOf(ProjectAccessDeniedException.class);
        verifyNoInteractions(provider, repository);
    }

    @Test
    void storedNameOfADirectoryEntryIsTheNormalizedDnOrTheName() {
        assertThat(WebSphereDirectorySearch.storedName(
                UserIdentity.Entry.parse(null, "cn=ECMConsGral, ou=Grupos,o=empresa")))
                .isEqualTo("cn=ecmconsgral,ou=grupos,o=empresa");
        assertThat(WebSphereDirectorySearch.storedName(UserIdentity.Entry.parse("JPerez", "JPerez")))
                .isEqualTo("jperez");
    }
}
