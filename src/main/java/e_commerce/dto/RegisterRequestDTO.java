package e_commerce.dto;

import java.time.LocalDate;
import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la solicitud de registro de un nuevo empleado
 * (usuario) enviada al endpoint POST /auth/register. Contiene los datos necesarios para
 * crear una cuenta: nombre de usuario, contraseña, rol y fecha de contratación. La
 * anotación @Data de Lombok genera getters y setters. Aunque el campo hireDate está
 * definido en este DTO, actualmente no se utiliza en AuthService.register() para crear
 * el usuario; en su lugar, se usa LocalDateTime.now() para establecer createdAt. El
 * campo hireDate está presente probablemente para futuras extensiones donde se requiera
 * registrar la fecha de contratación del empleado. El rol se valida contra el enum Role
 * mediante Role.valueOf(), aceptando solo "administrator" o "cliente". La contraseña se
 * codifica con BCryptPasswordEncoder antes de almacenarse.
 */
@Data
public class RegisterRequestDTO {

    /**
     * Nombre de usuario para la nueva cuenta. Se normaliza a minúsculas y se limpian
     * espacios al inicio/final antes de verificar duplicados en AuthService.register().
     */
    private String username;

    /**
     * Contraseña en texto plano que será codificada con BCrypt antes de almacenarse.
     * Debe viajar por HTTPS para protegerse durante la transmisión.
     */
    private String password;

    /**
     * Rol asignado al nuevo usuario. Debe ser uno de los valores del enum Role:
     * "administrator" o "cliente". Si el valor no coincide exactamente, AuthService
     * lanza una RuntimeException indicando que el rol es inválido.
     */
    private String rol;

    /**
     * Fecha de contratación del empleado. Actualmente definido en el DTO pero no
     * utilizado en la lógica de registro. Está disponible para futuras extensiones
     * donde se requiera registrar información adicional del empleado.
     */
    private LocalDate hireDate;
}
