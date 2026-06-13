package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la solicitud enviada por el cliente para
 * crear o actualizar una entrada en la lista de deseos. La anotacion @Data de Lombok
 * genera getters y setters. Contiene dos campos: idwr (identificador de la lista de
 * deseos) y cantidadDeseada (cantidad del producto que el usuario desea). El campo idwr
 * se utiliza en el futuro para referenciar la lista de deseos, mientras que cantidadDeseada
 * es el valor principal que se valida contra el stock disponible del producto en los
 * metodos createWishlists() y updateWishlists() del servicio WishlistsService.
 */
@Data
public class WishlistsRequestDTO {

    /**
     * Identificador de referencia para la lista de deseos. Actualmente definido en el
     * DTO pero no se utiliza en la logica de negocio de WishlistsService, donde el ID
     * de la lista de deseos se obtiene del path variable de la URL. Este campo podria
     * utilizarse en futuras versiones para operaciones batch o referencias cruzadas.
     */
    private Long idwr;

    /**
     * Cantidad deseada del producto que el usuario quiere agregar a su lista de deseos.
     * Se valida contra el stock disponible del producto: si la cantidad deseada supera
     * el stock, el servicio lanza una RuntimeException con el mensaje "Cantidad no
     * disponible para el producto: {id}". Puede ser null, en cuyo caso la lista de
     * deseos se crea sin cantidad especificada.
     */
    private Integer cantidadDeseada;
}
