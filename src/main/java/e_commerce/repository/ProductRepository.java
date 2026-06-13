package e_commerce.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import e_commerce.entity.Products;

/**
 * Repositorio JPA para la entidad Products que proporciona operaciones CRUD estandar
 * (findAll, findById, save, delete) heredadas de JpaRepository, ademas de un metodo
 * personalizado para buscar productos por nombre. Al extender JpaRepository<Products, Long>,
 * Spring Data JPA implementa automaticamente los metodos basicos en tiempo de ejecucion
 * sin necesidad de escribir codigo SQL. La interfaz sigue el patron de repositorio que
 * abstrae la capa de persistencia, permitiendo que los servicios (ProductService) trabajen
 * con objetos Java sin preocuparse por los detalles de la base de datos subyacente. La
 * consulta personalizada findByName() utiliza JPQL (Java Persistence Query Language) con
 * la anotacion @Query para buscar un producto especificamente por su nombre, lo cual es
 * necesario porque el metodo derivado findByNombre() no coincidiria con el nombre del
 * campo en la entidad (el campo se llama "name", no "nombre"). El uso de Optional como
 * tipo de retorno sigue las mejores practicas de Java 8+ para evitar NullPointerException
 * y obligar al llamante a considerar el caso de que el producto no exista.
 */
public interface ProductRepository extends JpaRepository<Products, Long> {

    /**
     * Busca un producto por su nombre exacto utilizando una consulta JPQL personalizada.
     * La consulta es equivalente a "SELECT p FROM Products p WHERE p.name = :name" y
     * retorna un Optional que estara presente si existe un producto con ese nombre, o
     * vacio si no se encuentra. Este metodo es utilizado por ProductService.createProduct()
     * para verificar que no exista un producto con el mismo nombre antes de crearlo,
     * evitando duplicados en el catalogo. La comparacion es exacta (case-sensitive) y
     * no ignora espacios en blanco, por lo que "Producto" y "producto" se considerarian
     * diferentes.
     *
     * @param name Nombre exacto del producto a buscar.
     * @return Optional que contiene el producto si existe, o Optional.empty() si no.
     */
    @Query("SELECT p FROM Products p WHERE p.name = :name")
    Optional<Products> findByName(String name);
}
