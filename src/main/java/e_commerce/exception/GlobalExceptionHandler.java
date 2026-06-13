package e_commerce.exception;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import e_commerce.dto.MessageResponseDTO;

/**
 * Manejador global de excepciones para los controladores REST de la aplicación. Está
 * anotado con @RestControllerAdvice, que es una especialización de @ControllerAdvice
 * diseñada específicamente para controladores REST, combinando @ControllerAdvice y
 * @ResponseBody. Esto significa que los métodos de esta clase capturan excepciones
 * lanzadas desde cualquier controlador (@RestController) de la aplicación y devuelven
 * respuestas HTTP con cuerpo JSON automáticamente, sin necesidad de envolverlas en
 * ResponseEntity manualmente. Esta clase implementa el patrón de manejo centralizado
 * de excepciones, eliminando la necesidad de bloques try-catch repetitivos en los
 * controladores. Cada método está anotado con @ExceptionHandler para una excepción
 * específica: MethodArgumentNotValidException (errores de validación @Valid), RuntimeException
 * (errores generales de negocio), JwtException (errores de token JWT) y SecurityAuthorizationException
 * (errores de permisos). Cada tipo de excepción se traduce a un código HTTP diferente
 * (400, 401 o 403) con mensajes descriptivos, siguiendo las convenciones REST para el
 * manejo de errores. Este enfoque centralizado también facilita el logging y el
 * monitoreo de errores desde un solo punto de la aplicación.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja las excepciones de validación de datos lanzadas cuando un argumento anotado
     * con @Valid en un controlador no cumple con las restricciones de validación (como
     * @NotNull, @Size, @Email, etc.). Spring lanza MethodArgumentNotValidException cuando
     * la validación falla, y este método captura todos los errores de campo individuales
     * y los devuelve como un mapa JSON donde las claves son los nombres de los campos y
     * los valores son los mensajes de error correspondientes. Por ejemplo, si el campo
     * "username" está vacío y "password" es demasiado corto, la respuesta será un objeto
     * JSON como {"username": "no debe estar vacío", "password": "debe tener al menos 6
     * caracteres"}. El código HTTP es 400 BAD REQUEST, indicando que la solicitud del
     * cliente contiene datos inválidos.
     *
     * @param ex Excepción de validación lanzada por Spring al fallar la validación @Valid.
     * @return Mapa con los nombres de los campos como claves y los mensajes de error como
     *         valores, envuelto en una respuesta HTTP 400 (BAD REQUEST).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    /**
     * Maneja cualquier excepción RuntimeException no capturada específicamente por otros
     * métodos de esta clase. RuntimeException es la superclase de la mayoría de las
     * excepciones de negocio en la aplicación, como las lanzadas por AuthService cuando
     * el usuario ya existe o la contraseña es incorrecta, o por WishlistsService cuando
     * el producto no se encuentra o la cantidad deseada supera el stock. El mensaje de
     * la excepción se envuelve en un MessageResponseDTO y se devuelve con código HTTP
     * 400 (BAD REQUEST). Este manejador genérico asegura que ninguna excepción no
     * capturada llegue al usuario como un error 500 interno del servidor, proporcionando
     * siempre una respuesta estructurada y significativa.
     *
     * @param ex Excepción RuntimeException capturada.
     * @return MessageResponseDTO con el mensaje de error, envuelto en HTTP 400.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<MessageResponseDTO> handleRuntimeException(RuntimeException ex) {
        MessageResponseDTO response = new MessageResponseDTO(ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja excepciones relacionadas con la validación de tokens JWT, como token
     * malformado, firma inválida o token expirado. Estas excepciones son lanzadas por
     * la librería JJWT cuando se intenta parsear o validar un token JWT. El mensaje de
     * error se construye anteponiendo "Token invalido: " al mensaje original de la
     * excepción, y se devuelve con código HTTP 401 (UNAUTHORIZED) para indicar que el
     * cliente debe autenticarse nuevamente. Aunque JwtValidationFilter ya maneja tokens
     * inválidos directamente en el filtro, este manejador sirve como respaldo para
     * situaciones donde el token se valida dentro de los servicios (como en AuthService).
     *
     * @param ex Excepción JwtException lanzada por la librería JJWT.
     * @return MessageResponseDTO con el mensaje de error, envuelto en HTTP 401.
     */
    @ExceptionHandler(io.jsonwebtoken.JwtException.class)
    public ResponseEntity<MessageResponseDTO> handleJwtException(io.jsonwebtoken.JwtException ex) {
        MessageResponseDTO response = new MessageResponseDTO("Token invalido: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Maneja excepciones de autorización de seguridad (SecurityAuthorizationException)
     * que se lanzan cuando un usuario no tiene permisos suficientes para realizar una
     * operación. A diferencia de RuntimeException que devuelve HTTP 400, esta excepción
     * específica devuelve HTTP 403 (FORBIDDEN), que es el código HTTP estándar para
     * indicar que el servidor entendió la solicitud pero se niega a autorizarla debido
     * a permisos insuficientes. Esta diferenciación de códigos HTTP permite a los
     * clientes de la API distinguir entre errores del cliente (400) y errores de
     * autorización (403), facilitando la implementación de lógica de manejo de errores
     * en el frontend.
     *
     * @param ex Excepción SecurityAuthorizationException lanzada por servicios como
     *           UserService cuando se valida el rol del usuario autenticado.
     * @return MessageResponseDTO con el mensaje de error, envuelto en HTTP 403.
     */
    @ExceptionHandler(SecurityAuthorizationException.class)
    public ResponseEntity<MessageResponseDTO> handleSecurityException(SecurityAuthorizationException ex) {
        MessageResponseDTO response = new MessageResponseDTO(ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }
}
