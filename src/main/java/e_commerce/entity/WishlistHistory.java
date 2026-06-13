package e_commerce.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la tabla "wishlist_history" en la base de datos MySQL. Esta
 * entidad funciona como un registro de auditoría (audit log) para todas las operaciones
 * realizadas sobre las listas de deseos del sistema. Cada vez que un usuario crea, actualiza
 * o elimina una entrada en su lista de deseos, el sistema registra un historial con los
 * detalles de la operación. Este diseño sigue el patrón de Event Sourcing a nivel de
 * aplicación: en lugar de modificar datos sin dejar rastro, cada cambio genera un evento
 * inmutable en la tabla de historial que puede ser consultado posteriormente para fines de
 * auditoría, trazabilidad o análisis de comportamiento del usuario. La anotación @Data de
 * Lombok genera los accesores y métodos estándar. La tabla se llama "wishlist_history" y
 * se mapea mediante @Table(name = "wishlist_history"). La relación @ManyToOne con Products
 * permite asociar cada registro de historial con el producto involucrado en la operación,
 * utilizando la clave foránea product_id y carga perezosa (LAZY). Los campos fecha,
 * tipoOperacion y userId capturan cuándo, qué y quién realizó la operación.
 */
@Data
@Entity
@Table(name = "wishlist_history")
public class WishlistHistory {

    /**
     * Identificador único del registro de historial, generado automáticamente mediante
     * IDENTITY (auto-incremento de MySQL). Es la clave primaria de la tabla y se genera
     * secuencialmente a medida que se registran nuevas operaciones sobre las listas de
     * deseos, proporcionando un orden cronológico implícito.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_wh;

    /**
     * Referencia al producto involucrado en la operación de lista de deseos. Es una
     * relación muchos-a-uno donde muchos registros de historial pueden referenciar el
     * mismo producto. La clave foránea se almacena en la columna "product_id". La carga
     * perezosa (FetchType.LAZY) evita cargar innecesariamente los datos completos del
     * producto al consultar el historial, mejorando el rendimiento en consultas masivas.
     * Este campo permite rastrear qué productos han sido más populares en las listas de
     * deseos a lo largo del tiempo.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Products products;

    /**
     * Cantidad instantánea del producto que se registró en el momento de la operación.
     * Este valor representa la cantidad deseada en el momento exacto en que se realizó
     * la operación (CREATE, UPDATE o DELETE), independientemente de si la cantidad cambió
     * posteriormente. Es un dato histórico congelado que permite reconstruir el estado
     * de la lista de deseos en cualquier punto del tiempo.
     */
    private Integer cantidadInstantanea;

    /**
     * Marca de tiempo que indica cuándo ocurrió la operación sobre la lista de deseos.
     * Se establece mediante LocalDateTime.now() en el momento de crear el registro de
     * historial, proporcionando una línea de tiempo precisa de todas las operaciones.
     * Se almacena como TIMESTAMP en MySQL y permite ordenar cronológicamente los eventos.
     */
    private LocalDateTime fecha;

    /**
     * Tipo de operación realizada sobre la lista de deseos. Los valores posibles son:
     * "CREATE" cuando se agrega un producto a la lista, "UPDATE" cuando se modifica la
     * cantidad deseada, y "DELETE" cuando se elimina un producto de la lista. Este campo
     * permite filtrar el historial por tipo de operación para análisis específicos, como
     * determinar cuántos productos se eliminan versus cuántos se agregan.
     */
    private String tipoOperacion;

    /**
     * Identificador del usuario que realizó la operación sobre la lista de deseos. Se
     * obtiene del contexto de seguridad (SecurityContext.getCurrentEmployeeId()) o del
     * usuario asociado a la lista de deseos (wishlists.getUser().getId()), dependiendo
     * de la operación. Este campo permite rastrear todas las operaciones realizadas por
     * un usuario específico para fines de auditoría y análisis de comportamiento.
     */
    private Long userId;
}
