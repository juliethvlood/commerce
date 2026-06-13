package e_commerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Clase de configuración general de la aplicación anotada con @Configuration, lo que
 * permite que Spring la procese durante el arranque para registrar beans en el contexto
 * de la aplicación. Esta clase se encarga principalmente de configurar el codificador
 * de contraseñas que se utiliza en toda la aplicación para hashear y verificar contraseñas
 * de usuarios de forma segura. La elección de BCrypt como algoritmo de hash no es casual:
 * BCrypt está diseñado específicamente para almacenar contraseñas porque incorpora un
 * factor de trabajo (coste) que hace que el hash sea computacionalmente costoso, lo que
 * dificulta los ataques de fuerza bruta incluso si la base de datos se ve comprometida.
 * El factor de coste por defecto de BCryptPasswordEncoder es 10 (2^10 iteraciones), que
 * ofrece un buen equilibrio entre seguridad y rendimiento. Este bean es inyectado por
 * Spring en AuthService (para registrar y autenticar usuarios) y en UserService (para
 * crear nuevos usuarios), reutilizando la misma instancia del codificador en toda la
 * aplicación y evitando la duplicación de configuración.
 */
@Configuration
public class AppConfig {

    /**
     * Registra un bean de tipo PasswordEncoder en el contexto de Spring utilizando la
     * implementación BCryptPasswordEncoder. Este bean se inyecta automáticamente en los
     * servicios que necesitan codificar o verificar contraseñas mediante @Autowired.
     * BCrypt utiliza internamente el algoritmo Blowfish para generar un hash de 60
     * caracteres que incluye el salt (aleatorio), el factor de coste y el hash resultante,
     * lo que elimina la necesidad de gestionar salts por separado. Cada llamada a encode()
     * genera un hash diferente incluso para la misma contraseña, gracias al salt aleatorio,
     * protegiendo contra ataques de arcoíris (rainbow table attacks). El método matches()
     * extrae el salt y el coste del hash almacenado para verificar si una contraseña en
     * texto plano corresponde al hash, todo de forma transparente para el desarrollador.
     *
     * @return Instancia de BCryptPasswordEncoder lista para usar en operaciones de hash
     *         y verificación de contraseñas.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
