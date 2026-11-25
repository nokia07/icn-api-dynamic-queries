package co.com.portalup.controller;

import co.com.portalup.dto.DirectoryEntryResponse;
import co.com.portalup.entity.PrincipalType;
import co.com.portalup.exception.SecurityUnavailableException;
import co.com.portalup.security.DirectorySearch;
import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Búsqueda de usuarios y grupos para la sección Seguridad del diálogo de proyectos; solo diseñadores
 * (DesignerAccessInterceptor). Devuelve los nombres tal como se guardan en tbl_icn_project_principals.
 */
@Validated
@RestController
@RequestMapping("/api/v1/directory")
public class DirectoryController {

    static final int MAX_RESULTS = 50;

    private final DirectorySearch directorySearch;

    public DirectoryController(DirectorySearch directorySearch) {
        this.directorySearch = directorySearch;
    }

    @GetMapping("/search")
    public ResponseEntity<List<DirectoryEntryResponse>> search(
            @RequestParam PrincipalType type,
            @RequestParam @NotBlank(message = "Escriba parte del nombre a buscar")
            @Size(max = 100, message = "El texto a buscar no puede superar los 100 caracteres") String q) {
        try {
            return ResponseEntity.ok(directorySearch.search(type, q.trim(), MAX_RESULTS));
        } catch (Exception e) {
            throw new SecurityUnavailableException("No se pudo buscar en el directorio de usuarios", e);
        }
    }
}
