package co.com.portalup.exception;

/** El usuario no tiene acceso al proyecto (tbl_icn_project_principals) o el proyecto no está disponible. */
public class ProjectAccessDeniedException extends RuntimeException {

    public ProjectAccessDeniedException(String message) {
        super(message);
    }
}
