package e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import e_commerce.entity.WishlistHistory;

/**
 * Repositorio JPA para la entidad WishlistHistory que proporciona operaciones CRUD
 * estandar heredadas de JpaRepository<WishlistHistory, Long>. Actualmente no define
 * metodos personalizados adicionales, por lo que solo ofrece las operaciones basicas
 * como findAll(), findById(), save(), delete() y count(). Este repositorio es utilizado
 * exclusivamente por WishlistsService para persistir los registros de auditoria cada
 * vez que se realiza una operacion CREATE, UPDATE o DELETE sobre una lista de deseos.
 * La simplicidad de este repositorio refleja que el historial es un almacen de solo
 * escritura (write-only) en la implementacion actual: los registros se crean pero
 * nunca se consultan a traves de la API REST. En una version futura, cuando se
 * implementen endpoints de consulta de historial, se agregarian metodos como
 * findByUserId() o findByProductId() para filtrar los registros de auditoria.
 */
public interface WishlistHistoryRepository extends JpaRepository<WishlistHistory, Long> {
}
