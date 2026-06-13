package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la solicitud de creación de un nuevo usuario
 * enviada por un administrador al endpoint POST /users. Contiene los campos necesarios
 * para dar de alta un usuario: username, password y rol. La anotación @Data de Lombok
 * genera getters, setters y demás métodos. A diferencia del RegisterRequestDTO del endpoint
 * de registro público, este DTO se utiliza en un endpoint protegido que requiere rol de
 * administrador (validado por UserService.validateAdminRole()). El campo rol permite al
 * administrador asignar cualquier rol disponible al nuevo usuario. La anotación @Valid
 * en el controlador puede activar validaciones si se agregan anotaciones jakarta.validation
 * a los campos de este DTO.
 */
@Data
public class UserRequestDTO {

    /**
     * Nombre de usuario para la nueva cuenta. Se verifica que no exista previamente
     * mediante UserRepository.findByUsername() antes de crear el usuario.
     */
    private String username;

    /**
     * Contraseña en texto plano que será codificada con BCryptPasswordEncoder antes de
     * almacenarse en la base de datos.
     */
    private String password;

    /**
     * Rol asignado al nuevo usuario. A diferencia del registro público donde el rol se
     * valida contra el enum Role, aquí el servicio asigna directamente el rol "cliente"
     * independientemente del valor enviado en la solicitud (el campo se ignora en la
     * implementación actual de UserService.createUser()). Esto puede ser un comportamiento
     * intencional o una limitación que debería revisarse.
     */
    private String rol;
}
