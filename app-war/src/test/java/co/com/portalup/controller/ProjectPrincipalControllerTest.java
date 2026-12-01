package co.com.portalup.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.com.portalup.dto.DirectoryEntryResponse;
import co.com.portalup.dto.ProjectPrincipalRequest;
import co.com.portalup.entity.PrincipalType;
import co.com.portalup.security.DesignerAccessService;
import co.com.portalup.security.DirectorySearch;
import co.com.portalup.service.ProjectPrincipalService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({ ProjectPrincipalController.class, DirectoryController.class })
class ProjectPrincipalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectPrincipalService projectPrincipalService;

    @MockBean
    private DirectorySearch directorySearch;

    @MockBean
    private DesignerAccessService designerAccessService;

    @Test
    @SuppressWarnings("unchecked")
    void designerReplacesThePrincipals() throws Exception {
        when(designerAccessService.canDesign()).thenReturn(true);

        mockMvc.perform(put("/api/v1/project/1/principals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"principals\":[{\"type\":\"GROUP\",\"name\":\"cn=a,o=b\",\"displayName\":\"A\"}]}"))
                .andExpect(status().isOk());

        ArgumentCaptor<List<ProjectPrincipalRequest>> captor = ArgumentCaptor.forClass(List.class);
        verify(projectPrincipalService).replace(eq(1L), captor.capture(), eq(null));
        assertThat(captor.getValue()).extracting(ProjectPrincipalRequest::getType).containsExactly(PrincipalType.GROUP);
    }

    @Test
    void invalidPrincipalsAre400() throws Exception {
        when(designerAccessService.canDesign()).thenReturn(true);

        mockMvc.perform(put("/api/v1/project/1/principals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"principals\":[{\"type\":\"GROUP\",\"name\":\" \"}]}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/v1/project/1/principals").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/v1/project/1/principals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"principals\":[{\"type\":\"ROLE\",\"name\":\"x\"}]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyDesignersSeeOrChangePrincipalsOrSearchTheDirectory() throws Exception {
        when(designerAccessService.canDesign()).thenReturn(false);

        mockMvc.perform(get("/api/v1/project/1/principals")).andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/project/1/principals").contentType(MediaType.APPLICATION_JSON)
                .content("{\"principals\":[]}")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/directory/search?type=GROUP&q=ecm")).andExpect(status().isForbidden());
        verifyNoInteractions(projectPrincipalService, directorySearch);
    }

    @Test
    void directorySearchPassesTypeAndTrimmedText() throws Exception {
        when(designerAccessService.canDesign()).thenReturn(true);
        when(directorySearch.search(PrincipalType.GROUP, "ecm", DirectoryController.MAX_RESULTS))
                .thenReturn(Collections.singletonList(new DirectoryEntryResponse(PrincipalType.GROUP, "cn=ecm,o=b", "ECM")));

        mockMvc.perform(get("/api/v1/directory/search").param("type", "GROUP").param("q", " ecm "))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/directory/search").param("type", "GROUP").param("q", " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void directoryFailureIs503() throws Exception {
        when(designerAccessService.canDesign()).thenReturn(true);
        when(directorySearch.search(eq(PrincipalType.USER), eq("x"), eq(DirectoryController.MAX_RESULTS)))
                .thenThrow(new IllegalStateException("sin UserRegistry"));

        mockMvc.perform(get("/api/v1/directory/search").param("type", "USER").param("q", "x"))
                .andExpect(status().isServiceUnavailable());
    }
}
