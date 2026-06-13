package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la respuesta con los datos de un producto,
 * utilizado tanto en la consulta de todos los productos (GET /products) como en las
 * respuestas de las operaciones de listas de deseos (crear, actualizar, consultar).
 * La anotación @Data de Lombok genera los getters y setters. Además de los campos
 * estándar del producto (id, nombre, descripción, precio, stock), este DTO incluye
 * campos adicionales (cantidadDeseada, mensaje) que solo se completan cuando el producto
 * se devuelve en el contexto de una lista de deseos. Cuando se usa en ProductService.getAllProducts(),
 * solo se llenan id_p, name, description, price y stock. Cuando se usa en WishlistsService,
 * también se llenan cantidadDeseada (con el valor de la lista de deseos) y mensaje (si
 * el producto está agotado). Esta versatilidad evita tener DTOs separados para cada
 * contexto, aunque a costa de tener campos que pueden ser null dependiendo del uso.
 */
@Data
public class ProductResponseDTO {

    /**
     * Identificador único del producto, mapeado desde el campo id de la entidad Products.
     * Se utiliza como referencia para operaciones de listas de deseos donde el cliente
     * especifica qué producto desea agregar mediante su ID.
     */
    private Long id_p;

    /**
     * Nombre del producto, copiado directamente de la entidad Products.
     */
    private String name;

    /**
     * Descripción del producto, copiada directamente de la entidad Products.
     */
    private String description;

    /**
     * Precio unitario del producto, copiado directamente de la entidad Products.
     */
    private Double price;

    /**
     * Cantidad disponible en inventario, copiada directamente de la entidad Products.
     * Este valor se utiliza en WishlistsService para validar disponibilidad y para
     * generar mensajes de stock agotado cuando es 0 o null.
     */
    private Integer stock;

    /**
     * Cantidad deseada por el usuario, solo se completa cuando este DTO se utiliza en
     * el contexto de una lista de deseos (WishlistsService). En la consulta general de
     * productos (ProductService.getAllProducts()), este campo permanece null.
     */
    private Integer cantidadDeseada;

    /**
     * Mensaje informativo adicional sobre el producto, como "El producto 'X' ya no se
     * encuentra en stock" cuando el stock es 0 o null. Este campo solo se completa en
     * el contexto de listas de deseos y puede ser null en otros contextos.
     */
    private String mensaje;
}
