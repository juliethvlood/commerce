package e_commerce.dto;

import lombok.Data;

/**
 * DTO (Data Transfer Object) que representa la solicitud de creación de un nuevo producto
 * enviada por el cliente al endpoint POST /products. Contiene todos los datos necesarios
 * para dar de alta un producto en el catálogo: nombre, descripción, precio y stock. La
 * anotación @Data de Lombok genera los getters, setters y métodos estándar. Spring
 * deserializa automáticamente el cuerpo JSON de la petición a este objeto. Los datos
 * de este DTO se utilizan en ProductService.createProduct() para construir una nueva
 * entidad Products y persistirla en la base de datos. No se incluye el campo id porque
 * es generado automáticamente por la base de datos mediante auto-incremento.
 */
@Data
public class ProductRequestDTO {

    /**
     * Nombre del nuevo producto. Debe ser único en el sistema, ya que ProductService
     * verifica mediante ProductRepository.findByName() que no exista un producto con
     * el mismo nombre antes de crearlo, lanzando una RuntimeException si ya existe.
     */
    private String name;

    /**
     * Descripción detallada del producto, que puede incluir especificaciones técnicas,
     * características y cualquier información relevante para el cliente. Se almacena
     * tal cual en la entidad Products y se retorna en las respuestas de consulta.
     */
    private String description;

    /**
     * Precio unitario del producto como valor numérico decimal (Double). Representa el
     * costo que el cliente debe pagar por una unidad del producto. Se valida a nivel de
     * aplicación: valores negativos o nulos causarían comportamientos inesperados en el
     * cálculo de totales, aunque actualmente no hay una validación explícita en el DTO.
     */
    private Double price;

    /**
     * Cantidad disponible en inventario del producto al momento de crearlo. Es un valor
     * entero que representa el número de unidades disponibles. Este stock inicial se
     * compara posteriormente con las cantidades deseadas en las listas de deseos para
     * validar disponibilidad.
     */
    private Integer stock;
}
