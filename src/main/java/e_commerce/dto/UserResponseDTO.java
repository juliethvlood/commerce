package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la respuesta con los datos de un usuario.
 * Actualmente definido en el códigobase pero no se utiliza en los servicios o controladores
 * existentes. Está preparado para futuras implementaciones donde se requiera devolver
 * información del usuario al cliente, como en un endpoint GET /users/{id}. La anotación
 * @Data de Lombok genera getters y setters. Contiene los campos básicos del usuario:
 * id (clave primaria), username (nombre de usuario) y rol (rol asignado). Cuando se
 * implemente la funcionalidad correspondiente, este DTO permitirá devolver datos del
 * usuario sin exponer información sensible como la contraseña o la fecha de creación.
 */
@Data
public class UserResponseDTO {

    /**
     * Identificador único del usuario en la base de datos.
     */
    private Long id;

    /**
     * Nombre de usuario asociado a la cuenta.
     */
    private String username;

    /**
     * Rol del usuario ("administrator" o "cliente").
     */
    private String rol;
}
