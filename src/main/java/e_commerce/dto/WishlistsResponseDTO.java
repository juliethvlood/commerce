package e_commerce.dto;

import java.util.List;
import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la respuesta del servidor para las
 * operaciones relacionadas con listas de deseos: creacion, consulta, actualizacion.
 * Contiene el identificador de la lista (idwr), una lista de objetos ProductResponseDTO
 * con los detalles de los productos incluidos, y la cantidad deseada. La anotacion @Data
 * de Lombok genera getters y setters. En el caso de getWishlistsByUserId(), la lista
 * productoResponseDTO contiene todos los productos en la lista de deseos del usuario,
 * cada uno con su cantidad deseada y posibles mensajes de stock agotado. En el caso de
 * createWishlists() y updateWishlists(), la lista contiene un unico producto. El campo
 * cantidadDeseada a nivel de response agrega la cantidad total, aunque cada producto
 * ya tiene su propia cantidad en ProductResponseDTO.cantidadDeseada, lo que genera
 * redundancia en la respuesta.
 */
@Data
public class WishlistsResponseDTO {

    /**
     * Identificador de la lista de deseos. En createWishlists() y updateWishlists(),
     * contiene el ID de la entrada individual (id_w de la entidad Wishlists). En
     * getWishlistsByUserId(), contiene el ID del usuario, no el de la lista, lo que
     * es semanticamente incorrecto y podria causar confusion en el cliente.
     */
    private Long idwr;

    /**
     * Lista de productos incluidos en la respuesta, cada uno representado como un
     * ProductResponseDTO con los detalles del producto y la cantidad deseada.
     */
    private List<ProductResponseDTO> productoResponseDTO;

    /**
     * Cantidad deseada total a nivel de la respuesta. Contiene el mismo valor que
     * ProductResponseDTO.cantidadDeseada del unico producto en el caso de creacion
     * y actualizacion, creando redundancia en los datos de respuesta.
     */
    private Integer cantidadDeseada;
}
