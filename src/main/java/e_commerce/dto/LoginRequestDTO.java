package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la solicitud de inicio de sesión enviada
 * por el cliente al endpoint POST /auth/login. Contiene las credenciales del usuario:
 * username y password en texto plano. La anotación @Data de Lombok genera los getters,
 * setters y demás métodos estándar. Spring deserializa automáticamente el cuerpo JSON
 * de la petición a este objeto gracias a @RequestBody en el controlador. Los campos no
 * tienen anotaciones de validación (@NotNull, @NotEmpty) porque la validación se realiza
 * manualmente en AuthService.login(), donde se verifica que el usuario existe y que la
 * contraseña coincide con el hash almacenado. En una versión futura, podrían agregarse
 * anotaciones de validación como @NotBlank para delegar la validación inicial a Spring.
 */
@Data
public class LoginRequestDTO {

    /**
     * Nombre de usuario registrado en el sistema. Se utiliza para buscar al usuario en
     * la base de datos mediante UserRepository.findByUsername() durante el proceso de
     * autenticación. Si el username no existe, AuthService.login() lanza una excepción.
     */
    private String username;

    /**
     * Contraseña en texto plano del usuario. Se compara con el hash BCrypt almacenado
     * en la base de datos mediante passwordEncoder.matches(). Si la contraseña no
     * coincide, AuthService.login() lanza una excepción de autenticación. La contraseña
     * viaja en texto plano en el cuerpo de la petición, por lo que es obligatorio usar
     * HTTPS en producción para protegerla durante la transmisión.
     */
    private String password;
}
