package co.com.portalup.security;

import co.com.portalup.exception.DesignerAccessDeniedException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Toda la API, lecturas incluidas, solo para los usuarios de los grupos del diseñador (DesignerAccessService): con curl
 * nadie más puede listar los proyectos ni leer las consultas. Las rutas que usan todos ("Consultas": /me/**, y
 * /designer-access, /ping) las excluye DesignerAccessConfig. OPTIONS pasa (preflight, sin datos).
 */
public class DesignerAccessInterceptor implements HandlerInterceptor {

    private static final Log LOG = LogFactory.getLog(DesignerAccessInterceptor.class);

    private final DesignerAccessService designerAccessService;

    public DesignerAccessInterceptor(DesignerAccessService designerAccessService) {
        this.designerAccessService = designerAccessService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String method = request.getMethod();
        if ("OPTIONS".equals(method)) {
            return true;
        }
        if (!designerAccessService.canDesign()) {
            LOG.info("Solicitud rechazada: " + request.getRemoteUser() + " no pertenece a un grupo del diseñador ("
                    + method + " " + request.getRequestURI() + ")");
            throw new DesignerAccessDeniedException(
                    "El usuario no pertenece a un grupo con acceso al diseñador de consultas");
        }
        return true;
    }
}
