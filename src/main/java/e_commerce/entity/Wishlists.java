package e_commerce.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la tabla "wishlists" en la base de datos. Esta tabla actúa
 * como una tabla de unión (join table) entre users y products, implementando una relación
 * muchos-a-muchos con atributos adicionales. Cada registro en esta tabla asocia un usuario
 * con un producto y almacena la cantidad deseada de ese producto por parte del usuario.
 * La anotación @Data de Lombok genera los getters, setters y métodos toString/equals/hashCode.
 * La clave primaria id_w se genera automáticamente mediante IDENTITY. Las relaciones
 * @ManyToOne con Products y Users establecen las claves foráneas product_id y user_id
 * respectivamente. La relación con Products es LAZY para evitar cargar innecesariamente
 * todos los datos del producto al consultar una lista de deseos. La relación con Users
 * tiene nullable = false, lo que significa que toda entrada en wishlists debe estar
 * asociada a un usuario existente, garantizando la integridad referencial a nivel de
 * base de datos y a nivel de JPA. Esta entidad es la propietaria de la relación
 * bidireccional con Products (el mappedBy = "product" está en la entidad Products).
 */
@Data
@Entity
@Table(name = "wishlists")
public class Wishlists {

    /**
     * Identificador único de la entrada en la lista de deseos, generado automáticamente
     * mediante la estrategia IDENTITY (auto-incremento de MySQL). Es la clave primaria
     * de la tabla y se utiliza para identificar, actualizar y eliminar entradas específicas
     * de la lista de deseos a través de los endpoints DELETE y PUT de WishlistsController.
     * Se retorna en las respuestas como "idwr" en el DTO WishlistsResponseDTO.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_w")
    private Long id_w;

    /**
     * Cantidad deseada del producto que el usuario ha indicado en su lista de deseos.
     * Este valor se valida contra el stock disponible del producto en WishlistsService:
     * si la cantidad deseada supera el stock, el servicio lanza una RuntimeException
     * informando que la cantidad no está disponible. Este campo puede ser nulo si el
     * usuario no especifica una cantidad al crear la lista de deseos.
     */
    private Integer cantidadDeseada;

    /**
     * Referencia al producto asociado a esta entrada de lista de deseos. Es una relación
     * muchos-a-uno (ManyToOne) donde muchas entradas de wishlists pueden referenciar el
     * mismo producto. La clave foránea se almacena en la columna "product_id" de la tabla
     * wishlists. La carga perezosa (FetchType.LAZY) asegura que los datos completos del
     * producto solo se carguen cuando se acceda al método getProduct(). Esta relación
     * es la contraparte del mappedBy = "product" en la entidad Products.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Products product;

    /**
     * Referencia al usuario propietario de esta entrada de lista de deseos. Es una relación
     * muchos-a-uno donde muchas entradas de wishlists pueden pertenecer al mismo usuario.
     * La clave foránea se almacena en la columna "user_id" de la tabla wishlists y no puede
     * ser nula (nullable = false), asegurando que cada lista de deseos tenga un usuario
     * propietario. Esta relación se utiliza en WishlistsRepository.findByUserId() para
     * consultar todas las listas de deseos de un usuario específico.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;
}
