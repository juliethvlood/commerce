package e_commerce.service;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import e_commerce.config.SecurityContext;
import e_commerce.dto.MessageResponseDTO;
import e_commerce.dto.UserRequestDTO;
import e_commerce.entity.Users;
import e_commerce.enums.Role;
import e_commerce.exception.SecurityAuthorizationException;
import e_commerce.repository.UserRepository;

/**
 * Servicio que gestiona las operaciones administrativas sobre usuarios del sistema.
 * Anotado con @Service, Spring lo registra como un bean en el contexto. Este servicio
 * implementa un control de acceso basado en roles (RBAC) mediante el metodo privado
 * validateAdminRole(), que verifica que el usuario autenticado tenga rol de administrador
 * antes de permitir cualquier operacion. Utiliza SecurityContext para obtener el rol del
 * usuario autenticado desde los atributos de la peticion HTTP (establecidos por
 * JwtValidationFilter). Depende de UserRepository para operaciones de persistencia y
 * de PasswordEncoder para codificar la contrasena del nuevo usuario. Actualmente solo
 * expone el metodo createUser() para que los administradores puedan crear nuevos usuarios
 * en el sistema. El metodo validateAdminRole() lanza SecurityAuthorizationException si el
 * rol no es "administrator", la cual es capturada por GlobalExceptionHandler y traducida
 * a una respuesta HTTP 403 FORBIDDEN. La anotacion @Transactional en createUser() asegura
 * que toda la operacion se ejecute en una transaccion de base de datos, revirtiendo
 * cualquier cambio si ocurre una excepcion durante el proceso.
 */
@Service
public class UserService {

    /** Repositorio para operaciones de persistencia de usuarios. */
    @Autowired
    private UserRepository userRepository;

    /** Codificador de contrasenas BCrypt para hash seguro. */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Contexto de seguridad para obtener el rol del usuario autenticado. */
    @Autowired
    private SecurityContext security;

    /**
     * Valida que el usuario autenticado en la peticion actual tenga el rol de
     * administrador. Obtiene el rol mediante SecurityContext.getCurrentRole() y lo
     * compara con el nombre del enum Role.administrator. Si el rol no coincide, lanza
     * una SecurityAuthorizationException con un mensaje descriptivo que incluye el rol
     * actual del usuario, permitiendo al cliente entender por que su solicitud fue
     * rechazada. Este metodo es privado y se llama al inicio de los metodos publicos
     * que requieren permisos de administrador, siguiendo el patron de guard clause
     * (clausula de guardia) para fallar rapido y evitar ejecucion innecesaria.
     *
     * @throws SecurityAuthorizationException Si el usuario autenticado no tiene rol
     *         de administrador.
     */
    private void validateAdminRole() {
        if (!Role.administrator.name().equals(security.getCurrentRole())) {
            throw new SecurityAuthorizationException(
                    "EL rol: '" + security.getCurrentRole() + "' no esta permitido");
        }
    }

    /**
     * Crea un nuevo usuario en el sistema con los datos proporcionados. Solo los
     * usuarios con rol de administrador pueden ejecutar esta operacion, validado por
     * validateAdminRole(). El proceso incluye: verificar que el username no exista
     * previamente, asignar el rol "cliente" independientemente del valor enviado en
     * la solicitud (el campo rol del DTO se ignora), codificar la contrasena con
     * BCrypt, establecer la fecha de creacion, y persistir el usuario. La anotacion
     * @Transactional asegura que toda la operacion sea atomica: si ocurre cualquier
     * excepcion durante el proceso, la transaccion se revierte y la base de datos
     * queda en un estado consistente. Si el username ya existe, lanza RuntimeException.
     *
     * @param request DTO con los datos del nuevo usuario: username, password y rol
     *                (el rol se ignora, siempre se asigna "cliente").
     * @return MessageResponseDTO con el mensaje "Usuario creado exitosamente".
     * @throws SecurityAuthorizationException Si el usuario autenticado no es admin.
     * @throws RuntimeException Si el nombre de usuario ya existe en la base de datos.
     */
    @Transactional
    public MessageResponseDTO createUser(UserRequestDTO request) {
        validateAdminRole();
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException(
                    "El nombre de usuario ya existe: " + request.getUsername());
        }
        Role role = Role.cliente;
        Users user = new Users();
        user.setUsername(request.getUsername());
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
        return new MessageResponseDTO("Usuario creado exitosamente");
    }
}
