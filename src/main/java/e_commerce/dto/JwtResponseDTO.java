package e_commerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO (Data Transfer Object) que encapsula la respuesta del servidor después de una
 * autenticación exitosa mediante login o refresh de token. Contiene el token JWT que
 * el cliente debe incluir en el header Authorization de las siguientes peticiones, el
 * rol del usuario autenticado para que el frontend pueda adaptar la interfaz según los
 * permisos, y el nombre del usuario para mostrar en la interfaz. La anotación @Data de
 * Lombok genera getters, setters, toString(), equals() y hashCode(). @AllArgsConstructor
 * genera un constructor con todos los campos, que es utilizado por AuthService.login()
 * y AuthService.refreshToken() para construir la respuesta de forma concisa.
 */
@Data
@AllArgsConstructor
public class JwtResponseDTO {

    /**
     * Token JWT firmado que el cliente debe incluir en el header "Authorization" con el
     * formato "Bearer {token}" en todas las peticiones autenticadas. Contiene los claims
     * de identidad y rol del usuario firmados criptográficamente.
     */
    private String jwt;

    /**
     * Nombre del rol del usuario autenticado ("administrator" o "cliente"), extraído del
     * token JWT o de la base de datos durante el login. Permite al frontend determinar
     * qué funcionalidades mostrar según el nivel de permisos del usuario.
     */
    private String role;

    /**
     * Nombre de usuario (username) de la persona autenticada, utilizado para mostrar un
     * saludo personalizado o identificar al usuario en la interfaz sin necesidad de
     * parsear el token JWT en el frontend.
     */
    private String name;
}
