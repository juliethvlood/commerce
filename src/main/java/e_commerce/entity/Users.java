package e_commerce.entity;

import java.time.LocalDateTime;
import e_commerce.enums.Role;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la tabla "users" en la base de datos MySQL. Cada instancia
 * corresponde a un usuario registrado en el sistema, ya sea administrador o cliente.
 * La anotación @Entity mapea esta clase a una tabla relacional, y @Table(name = "users")
 * especifica el nombre de la tabla. Lombok @Data genera automáticamente los accesores
 * (getters/setters), toString(), equals() y hashCode(). El campo password almacena el
 * hash BCrypt de la contraseña del usuario, nunca la contraseña en texto plano, siguiendo
 * las mejores prácticas de seguridad. El campo role utiliza @Enumerated(EnumType.STRING)
 * para persistir el nombre del enum como una cadena legible ("administrator" o "cliente")
 * en lugar de usar el valor ordinal, lo que hace que los datos sean más portables y
 * resistentes a cambios en el orden de la enumeración. El campo createdAt se establece
 * en el momento del registro mediante LocalDateTime.now() en AuthService.register()
 * y UserService.createUser(), y se almacena como TIMESTAMP en MySQL. La relación con
 * Wishlists es uno-a-muchos implícita (no mapeada directamente aquí), donde la tabla
 * wishlists contiene una clave foránea user_id que referencia el id de esta tabla,
 * establecida mediante @JoinColumn(name = "user_id", nullable = false) en la entidad
 * Wishlists.
 */
@Data
@Entity
@Table(name = "users")
public class Users {

    /**
     * Identificador único del usuario, generado automáticamente mediante la estrategia
     * IDENTITY que utiliza el auto-incremento de MySQL. Sirve como clave primaria de la
     * tabla users y es referenciado por la clave foránea user_id en la tabla wishlists
     * para asociar cada lista de deseos al usuario que la creó. También se incluye en
     * los claims del token JWT (claim "userId") para que JwtValidationFilter pueda
     * identificar al usuario autenticado sin consultar la base de datos.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre de usuario único que sirve como identificador de login en el sistema. Se
     * almacena en minúsculas y sin espacios alrededor (trim) para evitar duplicados
     * accidentales por diferencias de mayúsculas/minúsculas. La unicidad se valida en
     * AuthService.register() y UserService.createUser() mediante una consulta en
     * UserRepository.findByUsername(). También se utiliza como subject (sub) en el token
     * JWT y es retornado en las respuestas de login y en el DTO UserResponseDTO.
     */
    private String username;

    /**
     * Hash de la contraseña del usuario generado por BCryptPasswordEncoder. Nunca se
     * almacena la contraseña en texto plano. El hash incluye el salt, el factor de coste
     * y el hash resultante en una cadena de 60 caracteres. La verificación se realiza
     * mediante passwordEncoder.matches() que compara la contraseña ingresada con el hash
     * almacenado. Este campo nunca se incluye en las respuestas de los endpoints para
     * evitar la exposición de información sensible.
     */
    private String password;

    /**
     * Rol del usuario dentro del sistema, almacenado como cadena (EnumType.STRING) en
     * la base de datos. Los valores posibles son "administrator" y "cliente" según la
     * enumeración Role. El rol determina los permisos: los administradores pueden crear
     * usuarios y gestionar productos, mientras que los clientes pueden gestionar sus
     * propias listas de deseos. Se incluye en el token JWT como claim "rolId" para que
     * SecurityContext.getCurrentRole() pueda verificar permisos sin consultar la BD.
     */
    @Enumerated(EnumType.STRING)
    private Role role;

    /**
     * Marca de tiempo que indica cuándo se registró el usuario en el sistema. Se
     * establece automáticamente en LocalDateTime.now() durante el registro y se almacena
     * como TIMESTAMP en MySQL. Este campo es útil para auditoría y para mostrar la fecha
     * de registro del usuario en la interfaz administrativa.
     */
    private LocalDateTime createdAt;
}
