package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) genérico para respuestas que solo contienen un mensaje
 * descriptivo, utilizado principalmente para confirmar operaciones exitosas o devolver
 * mensajes de error en un formato JSON estructurado. La anotación @Data de Lombok genera
 * el getter y setter para el campo message. Este DTO es el más utilizado en la aplicación:
 * aparece en AuthService.register() para confirmar registro, en ProductService.createProduct()
 * para confirmar creación, en UserService.createUser() para confirmar creación de usuario,
 * en WishlistsService.deleteWishlists() para confirmar eliminación, y en GlobalExceptionHandler
 * como cuerpo estándar de respuestas de error. La clase tiene un constructor público que
 * recibe el mensaje, permitiendo crear instancias de forma concisa con new MessageResponseDTO("texto").
 */
@Data
public class MessageResponseDTO {

    /**
     * Mensaje descriptivo de la operación realizada o del error ocurrido. Puede contener
     * texto informativo como "Empleado registrado exitosamente", "Producto creado con exito"
     * o mensajes de error como "El producto ya existe" o "Token invalido: ...".
     */
    private String message;

    /**
     * Construye un MessageResponseDTO con el mensaje especificado.
     *
     * @param message Texto descriptivo del resultado de la operación o del error.
     */
    public MessageResponseDTO(String message) {
        this.message = message;
    }
}
