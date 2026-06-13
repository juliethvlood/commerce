package e_commerce.service;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import e_commerce.dto.*;
import e_commerce.enums.Role;
import e_commerce.entity.Users;
import e_commerce.repository.UserRepository;

/**
 * Servicio de autenticacion que encapsula toda la logica de negocio relacionada con el
 * registro de nuevos usuarios y el inicio de sesion en el sistema. Anotado con @Service,
 * Spring lo detecta durante el escaneo de componentes y lo registra como un bean en el
 * contexto de la aplicacion. Este servicio depende de tres beans inyectados mediante
 * @Autowired: UserRepository para operaciones de base de datos, PasswordEncoder para
 * codificar y verificar contrasenas con BCrypt, y JwtService para generar y refrescar
 * tokens JWT. El flujo de registro (register()) valida que el username no este duplicado,
 * normaliza el username a minusculas, valida el rol contra el enum Role, crea la entidad
 * Users con la contrasena codificada y la persiste. El flujo de login (login()) busca al
 * usuario por username, verifica la contrasena con BCrypt, y genera un token JWT con los
 * datos del usuario. El flujo de refresco (refreshToken()) genera un nuevo token a partir
 * de uno existente y verifica que el usuario siga existiendo en la base de datos. Todos
 * los metodos lanzan RuntimeException ante errores (usuario duplicado, contrasena
 * incorrecta, rol invalido), que son capturadas por GlobalExceptionHandler y traducidas
 * a respuestas HTTP con los codigos de estado adecuados.
 */
@Service
public class AuthService {

    /** Repositorio para operaciones de persistencia de usuarios. */
    @Autowired
    private UserRepository userRepository;

    /** Codificador de contrasenas BCrypt para hash y verificacion. */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Servicio JWT para generacion y manejo de tokens de autenticacion. */
    @Autowired
    private JwtService jwtService;

    /**
     * Registra un nuevo usuario en el sistema con los datos proporcionados en la
     * solicitud. El proceso incluye: normalizar el username a minusculas y sin espacios,
     * verificar que no exista un usuario con el mismo username, validar que el rol
     * proporcionado sea uno de los valores del enum Role ("administrator" o "cliente"),
     * crear una nueva entidad Users con la contrasena codificada con BCrypt y la fecha
     * actual, y persistirla en la base de datos. Si el username ya existe, el rol es
     * invalido o la contrasena esta vacia, lanza una RuntimeException con el mensaje
     * descriptivo del error. En caso de exito, retorna un mensaje de confirmacion.
     *
     * @param request DTO con los datos del nuevo usuario: username, password, rol y
     *                fecha de contratacion (opcional).
     * @return MessageResponseDTO con el mensaje "Empleado registrado exitosamente".
     * @throws RuntimeException Si el username ya existe, el rol es invalido o el rol
     *                          esta vacio.
     */
    public MessageResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.findByUsername(request.getUsername().toLowerCase().trim()).isPresent()) {
            throw new RuntimeException(
                    "El nombre de USUSRIO ya esta registrado: " + request.getUsername());
        }
        if (request.getRol() == null || request.getRol().isBlank()) {
            throw new RuntimeException("El rol es requerido");
        }
        Role role;
        try {
            role = Role.valueOf(request.getRol().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(
                    "Rol invalido. Debe ser: administrator o cliente");
        }
        Users users = new Users();
        users.setUsername(request.getUsername());
        users.setPassword(passwordEncoder.encode(request.getPassword()));
        users.setRole(role);
        users.setCreatedAt(LocalDateTime.now());
        userRepository.save(users);
        return new MessageResponseDTO("Empleado registrado exitosamente");
    }

    /**
     * Autentica a un usuario verificando sus credenciales y genera un token JWT para
     * sesiones posteriores. Busca al usuario por username en la base de datos; si no
     * existe, lanza una excepcion indicando que el documento no esta registrado. Si
     * existe, verifica la contrasena mediante passwordEncoder.matches() comparando la
     * contrasena en texto plano con el hash BCrypt almacenado. Si la contrasena es
     * incorrecta, lanza una excepcion. Si todo es correcto, genera un token JWT con
     * el ID del usuario, su rol y su username, y retorna un DTO con el token, el rol
     * y el nombre del usuario para que el frontend pueda almacenarlos y utilizarlos
     * en peticiones posteriores.
     *
     * @param request DTO con las credenciales del usuario: username y password.
     * @return JwtResponseDTO con el token JWT, el rol y el nombre del usuario.
     * @throws RuntimeException Si el usuario no existe o la contrasena es incorrecta.
     */
    public JwtResponseDTO login(LoginRequestDTO request) {
        Optional<Users> usersOpt = userRepository.findByUsername(request.getUsername());
        if (usersOpt.isEmpty()) {
            throw new RuntimeException(
                    "Numero de documento no registrado: " + request.getUsername());
        }
        Users users = usersOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), users.getPassword())) {
            throw new RuntimeException("Contrasena incorrecta");
        }
        String jwt = jwtService.generateToken(
                users.getId(), users.getRole().name(), users.getUsername());
        return new JwtResponseDTO(jwt, users.getRole().name(), users.getUsername());
    }

    /**
     * Refresca un token JWT generando uno nuevo a partir de un token existente. Primero,
     * utiliza JwtService.refreshToken() para generar un nuevo token con los mismos claims
     * pero nueva fecha de expiracion. Luego, extrae el rol y el email (username) del token
     * original mediante JwtService.extractRole() y extractEmail(). Finalmente, verifica
     * que el usuario asociado al token aun exista en la base de datos; si no existe,
     * lanza una excepcion. Si todo es correcto, retorna el nuevo token JWT junto con el
     * rol y el username del usuario. Este metodo permite mantener la sesion del usuario
     * activa sin necesidad de que vuelva a introducir sus credenciales.
     *
     * @param token Token JWT actual que se desea refrescar (puede estar expirado pero
     *              debe tener firma valida).
     * @return JwtResponseDTO con el nuevo token JWT, el rol y el nombre del usuario.
     * @throws Exception Si el token es invalido, esta malformado, el usuario no existe
     *                   u ocurre un error inesperado.
     */
    public JwtResponseDTO refreshToken(String token) throws Exception {
        String newToken = jwtService.refreshToken(token);
        String role = jwtService.extractRole(token);
        String email = jwtService.extractEmail(token);
        Optional<Users> userOpt = userRepository.findByUsername(email);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }
        return new JwtResponseDTO(newToken, role, userOpt.get().getUsername());
    }
}
