package e_commerce.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import e_commerce.filter.JwtValidationFilter;

/**
 * Clase de configuración que registra el filtro de validación JWT (JwtValidationFilter)
 * en la cadena de filtros de la aplicación Spring Boot. La anotación @Configuration
 * asegura que Spring procese esta clase durante el arranque y ejecute los métodos
 * anotados con @Bean para registrar los filtros personalizados en el contenedor de
 * servlets. Aunque JwtValidationFilter ya está anotado con @Component y Spring lo
 * detectaría automáticamente, esta clase de configuración permite un control más preciso
 * sobre el orden de ejecución del filtro y los patrones de URL a los que se aplica.
 * El filtro se registra con orden Ordered.HIGHEST_PRECEDENCE para asegurar que la
 * validación del token JWT ocurra antes que cualquier otro filtro en la cadena,
 * garantizando que solo las peticiones autenticadas lleguen a los controladores REST,
 * a menos que la ruta esté excluida explícitamente (como /auth/**). La cobertura de
 * "/*" significa que el filtro se aplica a absolutamente todas las rutas de la
 * aplicación bajo el context-path /api/v1/.
 */
@Configuration
public class FilterConfig {

    /**
     * Crea y configura un FilterRegistrationBean para el JwtValidationFilter. Este bean
     * registra el filtro en el contenedor de servlets embebido (Tomcat) con la mayor
     * prioridad posible (Ordered.HIGHEST_PRECEDENCE). El patrón de URL "/*" asegura que
     * todas las rutas de la aplicación pasen por el filtro, incluyendo subrutas anidadas.
     * El filtro se encarga internamente de excluir las rutas públicas mediante el método
     * shouldNotFilter(), que omite la validación para los endpoints de autenticación
     * (/auth/login, /auth/register, /auth/refresh) para permitir el registro y login
     * sin un token JWT válido.
     *
     * @param jwtValidationFilter Instancia de JwtValidationFilter inyectada automáticamente
     *                            por Spring gracias a la anotación @Component en el filtro.
     * @return FilterRegistrationBean configurado con el filtro, el patrón de URL y el
     *         orden de precedencia.
     */
    @Bean
    public FilterRegistrationBean<JwtValidationFilter> jwtFilter(JwtValidationFilter jwtValidationFilter) {
        FilterRegistrationBean<JwtValidationFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(jwtValidationFilter);
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }
}
