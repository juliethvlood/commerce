package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la respuesta con los datos de un registro
 * del historial de listas de deseos. Actualmente definido en el códigobase pero no se
 * utiliza en los servicios o controladores existentes. Está preparado para futuras
 * implementaciones donde se requiera consultar el historial de operaciones realizadas
 * sobre las listas de deseos, como un endpoint GET /wishlists/history. La anotación
 * @Data de Lombok genera los getters y setters. Contiene los campos relevantes del
 * historial: id del registro, id del producto, nombre del producto y la cantidad que
 * se registró en el momento de la operación (cantidadInstantanea). Este DTO permitiría
 * mostrar al usuario un registro de todas las veces que ha modificado sus listas de
 * deseos, incluyendo qué productos agregó, eliminó oactualizó y en qué cantidades.
 */
@Data
public class WishlistHistoryResponse {

    /**
     * Identificador único del registro de historial en la base de datos.
     */
    private Long id_wh;

    /**
     * Identificador del producto asociado al registro de historial.
     */
    private Long productId;

    /**
     * Nombre del producto en el momento en que se registró el historial, para facilitar
     * la visualización sin necesidad de consultar la tabla de productos.
     */
    private String productName;

    /**
     * Cantidad del producto que se registró en el momento exacto de la operación, como
     * una instantánea congelada en el tiempo para propósitos de auditoría.
     */
    private Integer cantidadInstantanea;
}
