package e_commerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import e_commerce.dto.*;
import e_commerce.service.WishlistsService;

/**
 * Controlador REST que expone los endpoints para la gestion de listas de deseos
 * (wishlists) de los usuarios bajo la ruta base "/wishlists". Anotado con @RestController
 * y @RequestMapping("/wishlists"). Todos los endpoints requieren autenticacion JWT.
 * El controlador delega toda la logica de negocio en WishlistsService y expone cuatro
 * operaciones CRUD completas: crear una entrada en la lista (POST /wishlists/{id}),
 * consultar todas las entradas de un usuario (GET /wishlists/user/{userId}),
 * eliminar una entrada (DELETE /wishlists/{id}) y actualizar una entrada
 * (PUT /wishlists/{id}). Los errores lanzados por WishlistsService (como producto no
 * encontrado, cantidad no disponible, lista de deseos no encontrada) son RuntimeException
 * que GlobalExceptionHandler traduce automaticamente a respuestas HTTP 400 con mensajes
 * descriptivos. Nota: el endpoint de creacion usa @PathVariable Long id para el ID del
 * producto y @RequestBody para la cantidad deseada, mientras que el endpoint de consulta
 * usa @PathVariable Long userId para el ID del usuario.
 */
@RestController
@RequestMapping("/wishlists")
public class WishlistsController {

    /**
     * Servicio de listas de deseos inyectado por Spring que contiene toda la logica
     * de negocio para crear, consultar, actualizar y eliminar entradas de wishlists.
     */
    @Autowired
    private WishlistsService wishlistsService;

    /**
     * Endpoint POST /wishlists/{id} para crear una nueva entrada en la lista de deseos
     * del usuario autenticado. El parametro {id} en la URL corresponde al ID del
     * producto que se desea agregar. La cantidad deseada se envía en el cuerpo de la
     * solicitud como JSON. Delega en WishlistsService.createWishlists() que valida la
     * existencia del producto, la autenticacion del usuario, la disponibilidad de stock,
     * y registra un evento de auditoria. Retorna HTTP 201 CREATED con los datos de la
     * entrada creada, incluyendo los detalles del producto y la cantidad deseada.
     *
     * @param id                   ID del producto a agregar a la lista de deseos.
     * @param wishlistsRequestDTO DTO con la cantidad deseada.
     * @return ResponseEntity con WishlistsResponseDTO y HTTP 201.
     */
    @PostMapping("/{id}")
    public ResponseEntity<WishlistsResponseDTO> createWishlists(
            @PathVariable Long id,
            @RequestBody WishlistsRequestDTO wishlistsRequestDTO) {
        WishlistsResponseDTO response =
                wishlistsService.createWishlists(id, wishlistsRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint GET /wishlists/user/{userId} para obtener todas las entradas de la lista
     * de deseos de un usuario especifico. El parametro {userId} es el ID del usuario
     * cuyas listas de deseos se desean consultar. Delega en WishlistsService.getWishlistsByUserId()
     * que recupera todas las entradas asociadas a ese usuario con los detalles completos
     * de cada producto. Retorna HTTP 200 OK con la lista de productos y las cantidades
     * deseadas. Si el usuario no tiene listas de deseos, el servicio lanza una excepcion.
     *
     * @param userId ID del usuario cuyas listas de deseos se consultan.
     * @return ResponseEntity con WishlistsResponseDTO y HTTP 200.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<WishlistsResponseDTO> getWishlistsByUser(
            @PathVariable Long userId) {
        WishlistsResponseDTO responseDTO =
                wishlistsService.getWishlistsByUserId(userId);
        return ResponseEntity.ok(responseDTO);
    }

    /**
     * Endpoint DELETE /wishlists/{id} para eliminar una entrada especifica de la lista
     * de deseos. El parametro {id} es el ID de la entrada en la tabla wishlists a
     * eliminar. Delega en WishlistsService.deleteWishlists() que primero registra un
     * evento de auditoria con tipo "DELETE" y luego elimina la entrada fisicamente.
     * Retorna HTTP 200 OK con un mensaje de confirmacion. Si la entrada no existe,
     * el servicio lanza una RuntimeException.
     *
     * @param id ID de la entrada en la lista de deseos a eliminar.
     * @return ResponseEntity con MessageResponseDTO y HTTP 200.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponseDTO> deleteWishlists(
            @PathVariable Long id) {
        MessageResponseDTO responseDTO =
                wishlistsService.deleteWishlists(id);
        return ResponseEntity.ok(responseDTO);
    }

    /**
     * Endpoint PUT /wishlists/{id} para actualizar la cantidad deseada de una entrada
     * existente en la lista de deseos. El parametro {id} es el ID de la entrada a
     * actualizar, y el cuerpo de la solicitud contiene la nueva cantidad deseada.
     * Delega en WishlistsService.updateWishlists() que valida que la nueva cantidad
     * no supere el stock disponible, registra un evento de auditoria con tipo "UPDATE",
     * y persiste el cambio. Retorna HTTP 200 OK con los datos actualizados de la
     * entrada, incluyendo los detalles del producto y la nueva cantidad deseada.
     *
     * @param id                   ID de la entrada en la lista de deseos a actualizar.
     * @param wishlistsRequestDTO DTO con la nueva cantidad deseada.
     * @return ResponseEntity con WishlistsResponseDTO y HTTP 200.
     */
    @PutMapping("/{id}")
    public ResponseEntity<WishlistsResponseDTO> updateWishlists(
            @PathVariable long id,
            @RequestBody WishlistsRequestDTO wishlistsRequestDTO) {
        WishlistsResponseDTO responseDTO =
                wishlistsService.updateWishlists(id, wishlistsRequestDTO);
        return ResponseEntity.ok(responseDTO);
    }
}
