package co.com.portalup.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * El plug-in de ICN llama a la API directamente desde el navegador, así que hay que permitir el origen de ICN.
 * Orígenes separados por coma en cors.allowed-origins.
 * Solo se registra en el perfil local (ICN y la API en orígenes distintos) y si la propiedad existe, aunque alguien
 * la defina en el servidor (variable de entorno, propiedad JVM). En WebSphere la API va
 * en el mismo host que ICN y no debe haber CORS, igual que /portalUpApp: con un proxy delante (IHS, puerto 444) Spring
 * ve otro host/puerto que el Origin del navegador, trata el POST como cross-origin y responde 403 "Invalid CORS request".
 */
@Configuration
@Profile("local")
@ConditionalOnProperty("cors.allowed-origins")
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    public CorsConfig(@Value("${cors.allowed-origins:}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("Content-Type", "Accept")
                .exposedHeaders("Location");
    }
}
