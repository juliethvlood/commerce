package e_commerce.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import e_commerce.dto.*;
import e_commerce.service.ProductService;

/**
 * Controlador REST que expone los endpoints para la gestion de productos del catalogo
 * bajo la ruta base "/products". Anotado con @RestController para indicar que devuelve
 * datos JSON directamente, y @RequestMapping("/products") para establecer el prefijo
 * de ruta. Todos los endpoints de este controlador requieren autenticacion JWT porque
 * no estan excluidos en JwtValidationFilter.shouldNotFilter(). El controlador delega
 * toda la logica de negocio en ProductService, manteniendo los metodos simples y
 * centrados exclusivamente en la capa de presentacion HTTP. Expone dos endpoints:
 * POST /products para crear un nuevo producto (requiere rol de administrador validado
 * a nivel de servicio) y GET /products para listar todos los productos del catalogo
 * (accesible para cualquier usuario autenticado). Los errores lanzados por ProductService
 * (como producto duplicado) son capturados por GlobalExceptionHandler.handleRuntimeException()
 * que los traduce automaticamente a respuestas HTTP 400 con mensajes descriptivos.
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    /**
     * Servicio de productos inyectado por Spring que contiene la logica de negocio
     * para crear y consultar productos del catalogo.
     */
    @Autowired
    private ProductService productService;

    /**
     * Endpoint POST /products para crear un nuevo producto en el catalogo. Recibe
     * los datos del producto (nombre, descripcion, precio, stock) en el cuerpo de
     * la solicitud como JSON, los deserializa a ProductRequestDTO, y delega en
     * ProductService.createProduct() para persistir el producto. Si el producto
     * se crea exitosamente, retorna HTTP 201 CREATED con un mensaje de confirmacion.
     * Si el nombre del producto ya existe, ProductService lanza una RuntimeException
     * que GlobalExceptionHandler traduce a HTTP 400. Actualmente no hay validacion
     * de rol a nivel de controlador, por lo que cualquier usuario autenticado puede
     * crear productos; la validacion de administrador deberia implementarse en una
     * version futura.
     *
     * @param productRequestDTO DTO con los datos del nuevo producto.
     * @return ResponseEntity con MessageResponseDTO y HTTP 201 si se creo el producto.
     */
    @PostMapping
    public ResponseEntity<MessageResponseDTO> createProduct(
            @RequestBody ProductRequestDTO productRequestDTO) {
        MessageResponseDTO responseDTO =
                productService.createProduct(productRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    /**
     * Endpoint GET /products para obtener todos los productos del catalogo. Delega
     * en ProductService.getAllProducts() que recupera todas las entidades Products
     * de la base de datos y las transforma a una lista de ProductResponseDTO. Cada
     * producto incluye su id, nombre, descripcion, precio y stock. Si el catalogo
     * esta vacio, retorna una lista vacia con HTTP 200 OK. Este endpoint no recibe
     * parametros de consulta y actualmente no implementa paginacion, filtrado o
     * busqueda, por lo que en catalogos grandes podria tener problemas de rendimiento.
     *
     * @return ResponseEntity con la lista de ProductResponseDTO y HTTP 200.
     */
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        List<ProductResponseDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }
}
