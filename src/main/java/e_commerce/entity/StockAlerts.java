package e_commerce.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la tabla "stock_alerts" en la base de datos MySQL. Esta
 * entidad está diseñada para almacenar alertas de inventario cuando un producto alcanza
 * niveles de stock bajos, aunque actualmente la funcionalidad de notificación no está
 * implementada en los servicios de la aplicación. La entidad sirve como infraestructura
 * preparada para futuras extensiones del sistema donde se requiera notificar a los
 * administradores cuando un producto tenga poco inventario, o incluso notificar
 * automáticamente a los usuarios que tienen ese producto en sus listas de deseos.
 * La anotación @Data de Lombok genera los accesores y métodos estándar. La estructura
 * es simple: un identificador auto-generado (id_sa) y una relación @ManyToOne con la
 * entidad Products que vincula la alerta al producto con bajo stock. La relación utiliza
 * carga perezosa (FetchType.LAZY) para optimizar el rendimiento. Cuando se implemente
 * la lógica de negocio, esta entidad podría extenderse para incluir campos como el
 * umbral de stock mínimo, la fecha de la alerta, el estado (activa/resuelta), y el
 * tipo de notificación (email, SMS, push).
 */
@Data
@Entity
public class StockAlerts {

    /**
     * Identificador único de la alerta de stock, generado automáticamente mediante la
     * estrategia IDENTITY que utiliza el auto-incremento de MySQL. Sirve como clave
     * primaria de la tabla stock_alerts y se asigna secuencialmente a medida que se
     * generan nuevas alertas.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_sa;

    /**
     * Referencia al producto que ha alcanzado un nivel de stock que requiere atención.
     * Es una relación muchos-a-uno (ManyToOne) donde muchas alertas pueden referenciar
     * el mismo producto a lo largo del tiempo. La clave foránea se almacena en la columna
     * "product_id" y se carga de forma perezosa (LAZY) para evitar traer datos innecesarios
     * del producto al consultar las alertas. Cuando se implemente la funcionalidad completa,
     * este campo permitirá identificar rápidamente qué productos necesitan reposición.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Products product;
}
