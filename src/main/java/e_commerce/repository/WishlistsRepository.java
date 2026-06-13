package e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import e_commerce.entity.Wishlists;

/**
 * Repositorio JPA para la entidad Wishlists que proporciona operaciones CRUD estandar
 * heredadas de JpaRepository<Wishlists, Long>, ademas de metodos personalizados para
 * consultar listas de deseos por usuario y verificar la existencia de una combinacion
 * de lista de deseos y producto. Spring Data JPA implementa automaticamente los metodos
 * basicos de persistencia. Los metodos personalizados utilizan @Query con JPQL para
 * consultas especificas que no pueden derivarse de la convencion de nomenclatura. Este
 * repositorio es utilizado exclusivamente por WishlistsService para todas las operaciones
 * sobre listas de deseos: crear, consultar por usuario, actualizar y eliminar. La
 * consulta findByUserId() es la mas importante porque permite recuperar todas las
 * entradas de lista de deseos de un usuario especifico, incluyendo los productos
 * asociados gracias a la relacion ManyToOne con Products.
 */
public interface WishlistsRepository extends JpaRepository<Wishlists, Long> {

    /**
     * Verifica si existe una entrada en la lista de deseos con un ID especifico y que
     * ademas este asociada a un producto especifico. Utiliza una consulta JPQL con
     * COUNT para determinar la existencia en lugar de cargar la entidad completa, lo
     * que es mas eficiente porque solo consulta el numero de registros que coinciden.
     * El resultado es true si existe al menos un registro que cumpla ambas condiciones,
     * false en caso contrario. Actualmente este metodo no se utiliza en los servicios
     * existentes, pero esta disponible para futuras validaciones donde se requiera
     * verificar la asociacion entre una lista de deseos y un producto antes de realizar
     * una operacion.
     *
     * @param id        Identificador de la entrada en la lista de deseos.
     * @param productId Identificador del producto a verificar.
     * @return true si existe una entrada con ese ID y producto, false en caso contrario.
     */
    @Query("SELECT COUNT(w) > 0 FROM Wishlists w WHERE w.id_w = :id AND w.product.id = :productId")
    boolean existsByIdAndProductId(@Param("id") Long id, @Param("productId") Long productId);

    /**
     * Busca todas las entradas de lista de deseos asociadas a un usuario especifico.
     * La consulta JPQL "SELECT w FROM Wishlists w WHERE w.user.id = :userId" recupera
     * todas las filas de la tabla wishlists donde el user_id coincide con el parametro.
     * Gracias a la relacion @ManyToOne(fetch = FetchType.LAZY) con Products, cada
     * entrada incluye una referencia al producto que puede cargarse bajo demanda. Este
     * metodo es utilizado por WishlistsService.getWishlistsByUserId() para obtener todos
     * los deseos de un usuario y construir la respuesta con los detalles de cada producto.
     * Si el usuario no tiene listas de deseos, retorna una lista vacia.
     *
     * @param userId Identificador del usuario cuyas listas de deseos se desean consultar.
     * @return Lista de entidades Wishlists asociadas al usuario, o lista vacia si no
     *         hay ninguna.
     */
    @Query("SELECT w FROM Wishlists w WHERE w.user.id = :userId")
    java.util.List<Wishlists> findByUserId(@Param("userId") Long userId);
}
