package co.com.portalup.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.com.portalup.dto.ProjectComposeResponse;
import co.com.portalup.exception.ProjectAccessDeniedException;
import co.com.portalup.exception.SecurityUnavailableException;
import co.com.portalup.security.DesignerAccessService;
import co.com.portalup.security.ProjectAccessService;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MeProjectsController.class)
class MeProjectsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectAccessService projectAccessService;

    @MockBean
    private DesignerAccessService designerAccessService;

    @BeforeEach
    void notADesigner() throws Exception {
        // "Consultas" la usan todos: /me/** no exige el grupo del diseñador.
        when(designerAccessService.canDesign()).thenReturn(false);
    }

    @Test
    void listsTheVisibleProjectsForAnyUser() throws Exception {
        when(projectAccessService.listAccessibleProjects()).thenReturn(Collections.singletonList(
                new ProjectComposeResponse(1L, "A", "Proyecto A", null, null, Collections.emptyList())));

        mockMvc.perform(get("/api/v1/me/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void accessIs204WhenAllowedAnd403WhenNot() throws Exception {
        mockMvc.perform(get("/api/v1/me/projects/1/access")).andExpect(status().isNoContent());

        doThrow(new ProjectAccessDeniedException("El usuario no tiene acceso al proyecto 2"))
                .when(projectAccessService).checkAccess(2L);
        mockMvc.perform(get("/api/v1/me/projects/2/access"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("El usuario no tiene acceso al proyecto 2"));
    }

    @Test
    void failureToDecideIs503() throws Exception {
        when(projectAccessService.listAccessibleProjects())
                .thenThrow(new SecurityUnavailableException("No se pudo verificar el acceso a los proyectos", null));
        doThrow(new SecurityUnavailableException("No se pudo verificar el acceso a los proyectos", null))
                .when(projectAccessService).checkAccess(1L);

        mockMvc.perform(get("/api/v1/me/projects")).andExpect(status().isServiceUnavailable());
        mockMvc.perform(get("/api/v1/me/projects/1/access")).andExpect(status().isServiceUnavailable());
    }
}
