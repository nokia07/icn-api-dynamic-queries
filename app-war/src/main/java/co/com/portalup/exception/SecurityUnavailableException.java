package co.com.portalup.exception;

/** No se pudo decidir el acceso (base de datos o registro de usuarios de WebSphere): se responde 503, nunca se permite. */
public class SecurityUnavailableException extends RuntimeException {

    public SecurityUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
