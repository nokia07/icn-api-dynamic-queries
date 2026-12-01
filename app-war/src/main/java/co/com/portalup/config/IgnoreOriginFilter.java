package co.com.portalup.config;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Fuera del perfil local la API no valida CORS: le oculta a Spring la cabecera Origin, y Spring solo procesa CORS
 * cuando la hay. En WebSphere la API va en el mismo origen que ICN, pero detrás del IHS (puerto 444) Spring ve otro
 * host/puerto que el Origin del navegador y respondía 403 "Invalid CORS request" a los POST.
 * Sigue protegida contra CSRF: un navegador en otro origen manda preflight (OPTIONS) para POST JSON, PUT y DELETE, y
 * como la respuesta no lleva Access-Control-Allow-Origin, el navegador no envía la petición.
 */
@Component
@Profile("!local")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class IgnoreOriginFilter extends OncePerRequestFilter {

    private static final String ORIGIN = "Origin";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        chain.doFilter(request.getHeader(ORIGIN) == null ? request : new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                return ORIGIN.equalsIgnoreCase(name) ? null : super.getHeader(name);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                return ORIGIN.equalsIgnoreCase(name) ? Collections.<String>emptyEnumeration() : super.getHeaders(name);
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                List<String> names = Collections.list(super.getHeaderNames());
                names.removeIf(ORIGIN::equalsIgnoreCase);
                return Collections.enumeration(names);
            }
        }, response);
    }
}
