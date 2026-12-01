package co.com.portalup.security;

import co.com.portalup.dto.DirectoryEntryResponse;
import co.com.portalup.entity.PrincipalType;
import java.util.List;

/** Búsqueda de usuarios o grupos en el directorio que usa WebSphere; interfaz para poder probar sin WebSphere. */
public interface DirectorySearch {

    /** Hasta limit usuarios o grupos cuyo nombre contiene text. */
    List<DirectoryEntryResponse> search(PrincipalType type, String text, int limit) throws Exception;
}
