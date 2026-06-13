package e_commerce.entity;

import java.util.List;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la tabla "products" en la base de datos MySQL. Cada instancia
 * de esta clase corresponde a un producto disponible en el catálogo del sistema de comercio
 * electrónico. La anotación @Entity indica a JPA/Hibernate que esta clase debe ser mapeada
 * a una tabla de base de datos, y @Table(name = "products") especifica el nombre exacto
 * de la tabla. La anotación @Data de Lombok genera automáticamente los getters, setters,
 * toString(), equals() y hashCode() para todos los campos, eliminando el código boilerplate.
 * El campo id se genera automáticamente mediante la estrategia GenerationType.IDENTITY,
 * que delega en el auto-incremento de MySQL para asignar el identificador único. La
 * relación @OneToMany con Wishlists mapea la asociación bidireccional donde un producto
 * puede aparecer en múltiples listas de deseos, utilizando el campo "product" en la
 * entidad Wishlists como propietaria de la relación (mappedBy). Esta relación es
 * fundamental para consultar qué listas de deseos incluyen un producto específico y
 * para mantener la integridad referencial entre ambas tablas.
 */
@Data
@Entity
@Table(name = "products")
public class Products {

    /**
     * Identificador único del producto, generado automáticamente mediante la estrategia
     * IDENTITY que utiliza el auto-incremento de la columna en MySQL. Sirve como clave
     * primaria de la tabla y es referenciado por las entidades Wishlists (como product_id)
     * y StockAlerts (como product_id) para establecer relaciones de muchos a uno.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre descriptivo del producto, utilizado para identificar el producto en la
     * interfaz de usuario y en las listas de deseos. Se valida en ProductService.createProduct()
     * para evitar duplicados mediante una consulta JPQL en ProductRepository.findByName().
     */
    private String name;

    /**
     * Descripción detallada del producto que puede incluir características, especificaciones
     * técnicas o cualquier información relevante para el cliente. Es un campo de texto
     * que se muestra en la respuesta de los endpoints de productos.
     */
    private String description;

    /**
     * Precio unitario del producto en la moneda configurada (presumiblemente pesos
     * colombianos o dólares estadounidenses). Es un campo Double que permite valores
     * decimales para representar precios con centavos. Se incluye en las respuestas de
     * los DTOs de producto y lista de deseos.
     */
    private Double price;

    /**
     * Cantidad disponible en inventario del producto. Este valor es crítico porque se
     * compara con la cantidad deseada por el usuario en WishlistsService para validar
     * que haya suficiente stock antes de agregar un producto a la lista de deseos.
     * Si el stock es 0 o null, los métodos de lista de deseos agregan un mensaje
     * informativo al DTO de respuesta indicando que el producto ya no está disponible.
     */
    private Integer stock;

    /**
     * Lista de entradas en listas de deseos que referencian este producto. Es una
     * relación uno-a-muchos (OneToMany) mapeada por el campo "product" en la entidad
     * Wishlists. LAZY indica que Hibernate no cargará esta lista automáticamente al
     * consultar un producto, sino solo cuando se acceda al método getWishlistsList(),
     * mejorando el rendimiento al evitar consultas innecesarias. Esta relación es
     * bidireccional, siendo Wishlists la entidad propietaria (la que contiene la
     * clave foránea product_id).
     */
    @OneToMany(mappedBy = "product")
    private List<Wishlists> wishlistsList;
}
