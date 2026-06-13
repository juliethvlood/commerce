package e_commerce.filter;

import java.io.IOException;
import java.util.Collections;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import e_commerce.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import tools.jackson.databind.ObjectMapper;

/**
 * Filtro de validacion JWT que intercepta todas las peticiones HTTP entrantes antes de
 * que lleguen a los controladores REST, excepto las rutas de autenticacion publica.
 * Extiende OncePerRequestFilter, lo que garantiza que el filtro se ejecute una sola vez
 * por cada peticion, incluso si hay redirecciones internas o filtros anidados. Esta
 * clase es el componente central de la seguridad de la aplicacion: es la primera linea
 * de defensa que valida la identidad del usuario antes de permitir el acceso a los
 * recursos protegidos. La anotacion @Component permite que Spring detecte y registre
 * este filtro automaticamente, mientras que FilterConfig lo registra con la maxima
 * prioridad (HIGHEST_PRECEDENCE) para que se ejecute antes que cualquier otro filtro.
 * El flujo de trabajo del filtro es el siguiente: (1) extrae el header "Authorization"
 * de la peticion HTTP; (2) verifica que tenga el formato "Bearer <token>"; (3) valida
 * el token JWT mediante JwtService.isTokenValid(); (4) si es valido, extrae los claims
 * (username, userId, rolId) y los establece como atributos de la peticion para que
 * esten disponibles en las capas inferiores a traves de SecurityContext; (5) si no es
 * valido o el header falta, responde con HTTP 401 UNAUTHORIZED sin continuar la cadena
 * de filtros. Las rutas que comienzan con /auth/ quedan exentas de validacion mediante
 * el metodo shouldNotFilter() para permitir el registro y login sin autenticacion previa.
 * La implementacion incluye Lombok @Log4j2 para logging estructurado y utiliza un
 * ObjectMapper de Jackson para serializar las respuestas de error como JSON.
 */
@Component
@RequiredArgsConstructor
@Log4j2
public class JwtValidationFilter extends OncePerRequestFilter {

    /**
     * Servicio JWT inyectado por constructor (gracias a @RequiredArgsConstructor de
     * Lombok) que proporciona los metodos de validacion de tokens, extraccion de claims
     * y verificacion de expiracion. Este servicio es el unico bean del que depende este
     * filtro, manteniendo la responsabilidad del filtro limitada a la validacion HTTP.
     */
    private final JwtService jwtService;

    /**
     * ObjectMapper de Jackson para serializar las respuestas de error como objetos JSON.
     * No se inyecta como bean de Spring sino que se crea como instancia directa porque
     * el filtro necesita una instancia simple y ligera sin configuracion especializada.
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Metodo central del filtro que se ejecuta en cada peticion HTTP. Valida el token
     * JWT del header Authorization y decide si la peticion debe continuar hacia el
     * controlador o ser rechazada. El proceso completo incluye: extraer el header
     * "Authorization", verificar que comience con "Bearer ", extraer el token, validarlo
     * con JwtService, extraer los claims (username, userId, rolId) si es valido,
     * establecerlos como atributos de la peticion (request.setAttribute), y continuar
     * la cadena de filtros con filterChain.doFilter(). Si el header falta, el formato
     * es incorrecto, o el token es invalido, el filtro escribe una respuesta JSON con
     * codigo 401 UNAUTHORIZED y NO llama a filterChain.doFilter(), deteniendo la
     * ejecucion de la peticion en seco. Esto asegura que ningun controlador o servicio
     * reciba una peticion no autenticada, implementando el principio de defensa en
     * profundidad en la primera capa de la aplicacion.
     *
     * @param request     Peticion HTTP entrante.
     * @param response    Respuesta HTTP saliente.
     * @param filterChain Cadena de filtros a continuar si la autenticacion es exitosa.
     * @throws ServletException Si ocurre un error en el procesamiento del filtro.
     * @throws IOException      Si ocurre un error de escritura en la respuesta.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(objectMapper.writeValueAsString(
                    Collections.singletonMap("error",
                            "Header Authorization es requerido con formato Bearer <token>")));
            return;
        }
        String token = authHeader.replaceFirst("Bearer ", "");
        try {
            if (jwtService.isTokenValid(token)) {
                String username = jwtService.extractUsername(token);
                String userId = jwtService.extractUserId(token);
                String rolId = jwtService.extractRolId(token);
                request.setAttribute("username", username);
                request.setAttribute("userId", userId);
                request.setAttribute("employeeId", userId);
                request.setAttribute("rolId", rolId);
                request.setAttribute("role", rolId);
                filterChain.doFilter(request, response);
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write(objectMapper.writeValueAsString(
                        Collections.singletonMap("error", "Token invalido o expirado")));
            }
        } catch (Exception e) {
            log.error("Error validando token: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(objectMapper.writeValueAsString(
                    Collections.singletonMap("error",
                            "Error validando el token: " + e.getMessage())));
        }
    }

    /**
     * Determina si el filtro NO debe aplicarse a una peticion especifica. Las rutas
     * de autenticacion publica (/auth/login, /auth/register, /auth/refresh) NO deben
     * pasar por la validacion JWT porque precisamente se usan para obtener el token.
     * La comparacion utiliza el contextPath mas la ruta relativa para funcionar
     * correctamente incluso si la aplicacion se despliega con un context-path diferente
     * al actual (/api/v1/). Gracias a este metodo, el filtro deja pasar las peticiones
     * de autenticacion sin validacion de token, permitiendo el flujo completo de
     * registro y login.
     *
     * @param request Peticion HTTP a evaluar.
     * @return true si la peticion NO debe filtrarse (rutas publicas), false si debe
     *         pasar por la validacion JWT.
     * @throws ServletException Si ocurre un error al determinar la exclusion.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        return path.startsWith(contextPath + "/auth/login") ||
                path.startsWith(contextPath + "/auth/register") ||
                path.startsWith(contextPath + "/auth/refresh");
    }
}
