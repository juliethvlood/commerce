package e_commerce.config;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * Componente de Spring (@Component) que actúa como fachada para acceder a la información
 * del usuario autenticado durante el procesamiento de una petición HTTP. Esta clase
 * utiliza RequestContextHolder, que es una clase de Spring que expone los atributos de
 * la petición actual a través de un ThreadLocal, lo que permite acceder a datos de la
 * solicitud desde cualquier capa de la aplicación (servicios, repositorios) sin necesidad
 * de pasar el objeto HttpServletRequest como parámetro en cada método. Los valores que
 * expone este contexto (role y employeeId) son establecidos previamente por
 * JwtValidationFilter durante la validación del token JWT, extrayéndolos de los claims
 * del token y asignándolos como atributos de la petición con request.setAttribute().
 * Este diseño evita tener que inyectar HttpServletRequest en cada service y centraliza
 * el acceso a la identidad del usuario autenticado, siguiendo el principio de
 * Responsabilidad Única. Si el atributo solicitado no existe (porque la petición pasó
 * por una ruta pública sin autenticación), los métodos retornan null, por lo que los
 * servicios que dependen de estos valores deben validar que no sean nulos antes de usarlos.
 */
@Component
public class SecurityContext {

    /**
     * Obtiene el rol del usuario autenticado desde los atributos de la petición HTTP
     * actual. Internamente consulta RequestContextHolder.currentRequestAttributes() para
     * acceder al ThreadLocal que almacena los atributos de la petición en curso, y
     * recupera el valor del atributo "role" que fue establecido por JwtValidationFilter
     * durante la validación del token JWT. Si el atributo no existe (por ejemplo, en una
     * petición que no pasó por el filtro JWT), retorna null. El valor retornado es una
     * cadena que representa el nombre del rol según el enum Role ("administrator" o
     * "cliente"). Este método es utilizado principalmente por UserService.validateAdminRole()
     * para verificar que el usuario autenticado tenga permisos de administrador antes de
     * realizar operaciones restringidas.
     *
     * @return Nombre del rol como String ("administrator" o "cliente"), o null si no
     *         hay un usuario autenticado en la petición actual.
     */
    public String getCurrentRole() {
        Object role = RequestContextHolder.currentRequestAttributes()
                .getAttribute("role", RequestAttributes.SCOPE_REQUEST);
        if (role != null) { return role.toString(); }
        else { return null; }
    }

    /**
     * Obtiene el ID del empleado (usuario) autenticado desde los atributos de la petición
     * HTTP actual. Funciona de manera análoga a getCurrentRole(), pero recupera el
     * atributo "employeeId" que fue establecido por JwtValidationFilter a partir del
     * claim "userId" del token JWT. El valor se retorna como Long para facilitar su uso
     * como clave primaria en las operaciones de base de datos. Si el atributo no está
     * presente, retorna null. Este método es utilizado por WishlistsService.createWishlists()
     * para obtener el ID del usuario que está creando una lista de deseos y así asociar
     * la lista al usuario correcto en la tabla wishlists.
     *
     * @return ID del usuario autenticado como Long, o null si no hay un usuario
     *         autenticado en la petición actual.
     */
    public Long getCurrentEmployeeId() {
        Object employeeId = RequestContextHolder.currentRequestAttributes()
                .getAttribute("employeeId", RequestAttributes.SCOPE_REQUEST);
        if (employeeId != null) { return Long.valueOf(employeeId.toString()); }
        else { return null; }
    }
}
