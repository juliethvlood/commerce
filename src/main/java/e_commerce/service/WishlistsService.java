package e_commerce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import e_commerce.config.SecurityContext;
import e_commerce.dto.MessageResponseDTO;
import e_commerce.dto.ProductResponseDTO;
import e_commerce.dto.WishlistsRequestDTO;
import e_commerce.dto.WishlistsResponseDTO;
import e_commerce.entity.Products;
import e_commerce.entity.Users;
import e_commerce.entity.WishlistHistory;
import e_commerce.entity.Wishlists;
import e_commerce.repository.ProductRepository;
import e_commerce.repository.UserRepository;
import e_commerce.repository.WishlistHistoryRepository;
import e_commerce.repository.WishlistsRepository;

/**
 * Servicio que gestiona toda la logica de negocio relacionada con las listas de deseos
 * (wishlists) de los usuarios. Anotado con @Service, Spring lo registra como un bean.
 * La anotacion @Transactional a nivel de clase indica que todos los metodos publicos
 * de este servicio se ejecutan dentro de una transaccion de base de datos, asegurando
 * la atomicidad y consistencia de las operaciones. Este servicio depende de cinco
 * repositorios/servicios inyectados mediante @Autowired: WishlistsRepository para
 * operaciones CRUD de listas de deseos, WishlistHistoryRepository para registrar el
 * historial de operaciones, ProductRepository para validar la existencia y stock de
 * productos, UserRepository para validar la existencia de usuarios, y SecurityContext
 * para obtener el ID del usuario autenticado. Las operaciones disponibles son: consultar
 * listas de deseos por usuario (getWishlistsByUserId()), crear una nueva entrada en la
 * lista (createWishlists()), eliminar una entrada (deleteWishlists()) y actualizar una
 * entrada existente (updateWishlists()). Cada operacion que modifica datos (crear,
 * actualizar, eliminar) registra automaticamente un registro en WishlistHistory para
 * fines de auditoria, capturando el tipo de operacion, la fecha, el producto involucrado
 * y la cantidad en ese momento. Las validaciones incluyen: existencia del producto,
 * existencia del usuario autenticado, disponibilidad de stock suficiente, y existencia
 * de la entrada de wishlist para operaciones de actualizacion y eliminacion.
 */
@Service
@Transactional
public class WishlistsService {

    /** Repositorio para operaciones CRUD sobre listas de deseos. */
    @Autowired
    private WishlistsRepository wishlistsRepository;

    /** Repositorio para registrar el historial de operaciones sobre listas de deseos. */
    @Autowired
    private WishlistHistoryRepository wishlistHistoryRepository;

    /** Repositorio para validar la existencia y stock de productos. */
    @Autowired
    private ProductRepository productRepository;

    /** Repositorio para validar la existencia de usuarios. */
    @Autowired
    private UserRepository userRepository;

    /** Contexto de seguridad para obtener el ID del usuario autenticado. */
    @Autowired
    private SecurityContext securityContext;

    /**
     * Obtiene todas las entradas de la lista de deseos de un usuario especifico.
     * Busca en la base de datos todas las entradas Wishlists cuyo user.id coincida
     * con el userId proporcionado. Si no encuentra ninguna, lanza una RuntimeException.
     * Para cada entrada encontrada, construye un ProductResponseDTO con los datos del
     * producto asociado (id, nombre, descripcion, precio, stock) y la cantidad deseada
     * desde la entrada de wishlist. Si el producto tiene stock 0 o null, agrega un
     * mensaje informativo al DTO indicando que el producto ya no esta en stock. Retorna
     * un WishlistsResponseDTO con el ID del usuario (no el ID de la lista de deseos)
     * y la lista de ProductResponseDTOs.
     *
     * @param userId Identificador del usuario cuyas listas de deseos se consultan.
     * @return WishlistsResponseDTO con la lista de productos y cantidades deseadas.
     * @throws RuntimeException Si no se encuentran listas de deseos para el usuario.
     */
    public WishlistsResponseDTO getWishlistsByUserId(Long userId) {
        List<Wishlists> wishlistEntries = wishlistsRepository.findByUserId(userId);

        if (wishlistEntries.isEmpty()) {
            throw new RuntimeException(
                    "No se encontraron deseos para el usuario con ID: " + userId);
        }

        List<ProductResponseDTO> productDTOs = wishlistEntries.stream().map(w -> {
            ProductResponseDTO dto = new ProductResponseDTO();
            dto.setId_p(w.getProduct().getId());
            dto.setName(w.getProduct().getName());
            dto.setDescription(w.getProduct().getDescription());
            dto.setPrice(w.getProduct().getPrice());
            dto.setStock(w.getProduct().getStock());
            dto.setCantidadDeseada(w.getCantidadDeseada());

            if (w.getProduct().getStock() == null || w.getProduct().getStock() <= 0) {
                dto.setMensaje("El producto '" + w.getProduct().getName()
                        + "' ya no se encuentra en stock");
            }

            return dto;
        }).toList();

        WishlistsResponseDTO responseDTO = new WishlistsResponseDTO();
        responseDTO.setIdwr(userId);
        responseDTO.setProductoResponseDTO(productDTOs);

        return responseDTO;
    }

    /**
     * Crea una nueva entrada en la lista de deseos para un producto especifico y el
     * usuario autenticado. Primero verifica que el producto exista en la base de datos;
     * si no, lanza una RuntimeException. Luego obtiene el ID del usuario autenticado
     * desde SecurityContext.getCurrentEmployeeId(); si es null, lanza una excepcion
     * indicando que el usuario no esta autenticado. Verifica que el usuario exista en
     * la base de datos. Valida que la cantidad deseada no supere el stock disponible
     * del producto. Si pasa todas las validaciones, crea una nueva entidad Wishlists
     * con el producto, el usuario y la cantidad deseada, y la persiste. Adicionalmente,
     * registra un evento de auditoria en WishlistHistory con tipo "CREATE", la fecha
     * actual, el producto y la cantidad. Retorna un WishlistsResponseDTO con los datos
     * de la entrada creada.
     *
     * @param productId            Identificador del producto a agregar a la lista.
     * @param wishlistsRequestDTO DTO con la cantidad deseada.
     * @return WishlistsResponseDTO con los datos de la entrada creada.
     * @throws RuntimeException Si el producto no existe, el usuario no esta autenticado,
     *         el usuario no existe en BD, o la cantidad deseada supera el stock.
     */
    @Transactional
    public WishlistsResponseDTO createWishlists(long productId,
            WishlistsRequestDTO wishlistsRequestDTO) {
        Products product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException(
                        "Producto no encontrado con ID: " + productId));

        Long userId = securityContext.getCurrentEmployeeId();
        if (userId == null) {
            throw new RuntimeException("Usuario no autenticado");
        }
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(
                        "Usuario no encontrado con ID: " + userId));

        if (wishlistsRequestDTO.getCantidadDeseada() != null
                && wishlistsRequestDTO.getCantidadDeseada() > product.getStock()) {
            throw new RuntimeException(
                    "Cantidad no disponible para el producto: " + productId);
        }

        Wishlists wishlists = new Wishlists();
        wishlists.setProduct(product);
        wishlists.setUser(user);
        if (wishlistsRequestDTO.getCantidadDeseada() != null) {
            wishlists.setCantidadDeseada(wishlistsRequestDTO.getCantidadDeseada());
        }
        Wishlists savedWishlist = wishlistsRepository.save(wishlists);

        WishlistHistory history = new WishlistHistory();
        history.setProducts(product);
        history.setCantidadInstantanea(wishlistsRequestDTO.getCantidadDeseada());
        history.setFecha(LocalDateTime.now());
        history.setTipoOperacion("CREATE");
        history.setUserId(userId);
        wishlistHistoryRepository.save(history);

        ProductResponseDTO productDTO = new ProductResponseDTO();
        productDTO.setId_p(product.getId());
        productDTO.setName(product.getName());
        productDTO.setDescription(product.getDescription());
        productDTO.setPrice(product.getPrice());
        productDTO.setStock(product.getStock());
        productDTO.setCantidadDeseada(savedWishlist.getCantidadDeseada());

        WishlistsResponseDTO responseDTO = new WishlistsResponseDTO();
        responseDTO.setIdwr(savedWishlist.getId_w());
        responseDTO.setCantidadDeseada(savedWishlist.getCantidadDeseada());
        responseDTO.setProductoResponseDTO(List.of(productDTO));

        return responseDTO;
    }

    /**
     * Elimina una entrada de la lista de deseos por su ID. Busca la entrada en la base
     * de datos; si no existe, lanza una RuntimeException. Antes de eliminar, registra
     * un evento de auditoria en WishlistHistory con los datos actuales de la entrada
     * (producto, cantidad deseada) y tipo "DELETE", incluyendo el ID del usuario
     * propietario si esta disponible. Luego elimina fisicamente la entrada de la tabla
     * wishlists. Retorna un mensaje de confirmacion. La anotacion @Transactional
     * heredada de la clase asegura que tanto el registro del historial como la
     * eliminacion se ejecuten en la misma transaccion, manteniendo la consistencia.
     *
     * @param id Identificador de la entrada en la lista de deseos a eliminar.
     * @return MessageResponseDTO con el mensaje "Lista de deseos eliminada con exito".
     * @throws RuntimeException Si no se encuentra una entrada con el ID especificado.
     */
    public MessageResponseDTO deleteWishlists(Long id) {
        Wishlists wishlists = wishlistsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Wishlist not found with id: " + id));

        WishlistHistory history = new WishlistHistory();
        history.setProducts(wishlists.getProduct());
        history.setCantidadInstantanea(wishlists.getCantidadDeseada());
        history.setFecha(LocalDateTime.now());
        history.setTipoOperacion("DELETE");
        history.setUserId(
                wishlists.getUser() != null ? wishlists.getUser().getId() : null);
        wishlistHistoryRepository.save(history);

        wishlistsRepository.delete(wishlists);
        return new MessageResponseDTO("Lista de deseos eliminada con exito");
    }

    /**
     * Actualiza la cantidad deseada de una entrada existente en la lista de deseos.
     * Busca la entrada por su ID; si no existe, lanza una RuntimeException. Obtiene
     * el producto asociado a la entrada y valida que la nueva cantidad deseada no
     * supere el stock disponible. Si la validacion pasa, actualiza la cantidad en la
     * entidad Wishlists y la persiste. Registra un evento de auditoria en
     * WishlistHistory con tipo "UPDATE", incluyendo la nueva cantidad, la fecha actual
     * y el ID del usuario propietario. Retorna un WishlistsResponseDTO con los datos
     * actualizados de la entrada. La actualizacion es completa: reemplaza el valor
     * anterior de cantidadDeseada con el nuevo valor del DTO.
     *
     * @param id                  Identificador de la entrada en la lista de deseos.
     * @param wishlistsRequestDTO DTO con la nueva cantidad deseada.
     * @return WishlistsResponseDTO con los datos actualizados de la entrada.
     * @throws RuntimeException Si la entrada no existe o la cantidad supera el stock.
     */
    public WishlistsResponseDTO updateWishlists(Long id,
            WishlistsRequestDTO wishlistsRequestDTO) {
        Wishlists wishlists = wishlistsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Wishlist not found with id: " + id));

        Products product = wishlists.getProduct();

        if (wishlistsRequestDTO.getCantidadDeseada() != null
                && wishlistsRequestDTO.getCantidadDeseada() > product.getStock()) {
            throw new RuntimeException(
                    "Cantidad no disponible para el producto: " + product.getId());
        }

        wishlists.setCantidadDeseada(wishlistsRequestDTO.getCantidadDeseada());
        wishlistsRepository.save(wishlists);

        WishlistHistory history = new WishlistHistory();
        history.setProducts(product);
        history.setCantidadInstantanea(wishlistsRequestDTO.getCantidadDeseada());
        history.setFecha(LocalDateTime.now());
        history.setTipoOperacion("UPDATE");
        history.setUserId(
                wishlists.getUser() != null ? wishlists.getUser().getId() : null);
        wishlistHistoryRepository.save(history);

        ProductResponseDTO productDTO = new ProductResponseDTO();
        productDTO.setId_p(product.getId());
        productDTO.setName(product.getName());
        productDTO.setDescription(product.getDescription());
        productDTO.setPrice(product.getPrice());
        productDTO.setStock(product.getStock());
        productDTO.setCantidadDeseada(wishlists.getCantidadDeseada());

        WishlistsResponseDTO responseDTO = new WishlistsResponseDTO();
        responseDTO.setIdwr(wishlists.getId_w());
        responseDTO.setCantidadDeseada(wishlists.getCantidadDeseada());
        responseDTO.setProductoResponseDTO(List.of(productDTO));

        return responseDTO;
    }
}
