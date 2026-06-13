package e_commerce.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import e_commerce.entity.Users;

/**
 * Repositorio JPA para la entidad Users que proporciona operaciones CRUD estandar
 * heredadas de JpaRepository<Users, Long>, ademas de un metodo personalizado para
 * buscar usuarios por nombre de usuario. Spring Data JPA implementa automaticamente
 * los metodos basicos (findAll, findById, save, delete) y tambien el metodo derivado
 * findByUsername() gracias a la convencion de nomenclatura: Spring Data analiza el
 * nombre del metodo y genera automaticamente la consulta "SELECT u FROM Users u WHERE
 * u.username = :username" sin necesidad de la anotacion @Query. Este repositorio es
 * utilizado por AuthService (para registro y login), UserService (para creacion de
 * usuarios) y JwtService (en refreshToken para verificar que el usuario aun existe).
 * El retorno Optional<Users> obliga a los servicios a manejar explicitamente el caso
 * de usuario no encontrado, ya sea lanzando una RuntimeException o manejandolo de
 * otra forma.
 */
public interface UserRepository extends JpaRepository<Users, Long> {

    /**
     * Busca un usuario por su nombre de usuario exacto. Spring Data JPA genera
     * automaticamente la consulta JPQL basandose en el nombre del metodo, que sigue
     * la convencion "findBy + NombreDelCampo". El campo "username" en la entidad Users
     * coincide exactamente con el nombre del metodo, por lo que no se requiere @Query.
     * Este metodo se utiliza en AuthService.register() para verificar que el nombre de
     * usuario no este registrado, en AuthService.login() para autenticar al usuario,
     * en UserService.createUser() para evitar duplicados, y en JwtService.refreshToken()
     * para verificar la existencia del usuario durante el refresco del token. La
     * busqueda es case-sensitive y debe coincidir exactamente con el valor almacenado.
     *
     * @param username Nombre de usuario a buscar (se normaliza a minusculas en los
     *                 servicios antes de llamar a este metodo).
     * @return Optional que contiene el usuario si existe, o Optional.empty() si no.
     */
    Optional<Users> findByUsername(String username);
}
