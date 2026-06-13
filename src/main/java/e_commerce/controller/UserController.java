package e_commerce.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import e_commerce.dto.MessageResponseDTO;
import e_commerce.dto.UserRequestDTO;
import e_commerce.exception.SecurityAuthorizationException;
import e_commerce.service.UserService;
import jakarta.validation.Valid;

/**
 * Controlador REST que expone los endpoints administrativos para la gestion de usuarios
 * bajo la ruta base "/users". Anotado con @RestController y @RequestMapping("/users").
 * Este controlador requiere autenticacion JWT y adicionalmente verifica que el usuario
 * autenticado tenga rol de administrador mediante UserService.validateAdminRole().
 * Actualmente solo expone un endpoint: POST /users para crear nuevos usuarios. El
 * controlador maneja explicitamente SecurityAuthorizationException para asegurar que
 * los errores de autorizacion se traduzcan a HTTP 403 (la excepcion tambien es capturada
 * por GlobalExceptionHandler, pero aqui se relanza para mantener la separacion de
 * responsabilidades). La anotacion @Valid en el parametro UserRequestDTO activa la
 * validacion automatica de Spring Boot si se agregan anotaciones de validacion a los
 * campos del DTO. Las excepciones de validacion serian manejadas por el metodo
 * handleValidationExceptions de GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/users")
public class UserController {

    /**
     * Servicio de usuarios inyectado por Spring que contiene la logica de negocio
     * para crear usuarios, incluyendo la validacion de rol de administrador.
     */
    @Autowired
    private UserService employeesService;

    /**
     * Endpoint POST /users para crear un nuevo usuario en el sistema. Solo los
     * administradores autenticados pueden ejecutar esta operacion. Recibe los datos
     * del nuevo usuario (username, password, rol) en el cuerpo de la solicitud como
     * JSON, que es deserializado a UserRequestDTO y validado con @Valid. Delega en
     * UserService.createUser() que primero verifica que el usuario autenticado tenga
     * rol de administrador, luego verifica que el username no exista, y finalmente
     * crea y persiste el usuario con rol "cliente". Si el usuario autenticado no es
     * administrador, UserService lanza SecurityAuthorizationException, que este metodo
     * captura y relanza para que GlobalExceptionHandler la maneje. Si ocurre cualquier
     * otro error (username duplicado, etc.), captura la excepcion y retorna HTTP 400.
     * En caso de exito, retorna HTTP 201 CREATED con un mensaje de confirmacion.
     *
     * @param userRequestDTO DTO con los datos del nuevo usuario (username, password, rol).
     * @return ResponseEntity con MessageResponseDTO y HTTP 201 si se creo el usuario,
     *         HTTP 403 si no es administrador, o HTTP 400 si hay errores de validacion.
     * @throws SecurityAuthorizationException Si el usuario autenticado no tiene permisos
     *         de administrador (relanzada para que GlobalExceptionHandler la maneje).
     */
    @PostMapping()
    public ResponseEntity<MessageResponseDTO> createUsers(
            @Valid @RequestBody UserRequestDTO userRequestDTO) {
        try {
            MessageResponseDTO response =
                    employeesService.createUser(userRequestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (SecurityAuthorizationException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new MessageResponseDTO(e.getMessage()));
        }
    }
}
