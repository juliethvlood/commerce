package e_commerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación E-Commerce que sirve como punto de entrada para el
 * arranque del sistema mediante Spring Boot. Está anotada con @SpringBootApplication,
 * que es una meta-anotación que combina @Configuration (permite definir beans adicionales
 * en la misma clase), @EnableAutoConfiguration (habilita la configuración automática de
 * Spring Boot basada en las dependencias del classpath) y @ComponentScan (escanea el
 * paquete base "e_commerce" y sus subpaquetes en busca de componentes, servicios,
 * repositorios y controladores). Al ejecutar el método main(), SpringApplication.run()
 * inicia el ciclo de vida completo de la aplicación: levanta el contenedor de IoC de
 * Spring, configura la fuente de datos, inicializa JPA/Hibernate, despliega los filtros
 * de seguridad JWT, monta los controladores REST en el contexto /api/v1/ y expone los
 * endpoints en el puerto 9090. Esta clase no requiere configuración adicional porque todo
 * está externalizado en el archivo application.yaml.
 */
@SpringBootApplication
public class ECommerceApplication {

    /**
     * Método principal que inicia la aplicación Spring Boot. Internamente,
     * SpringApplication.run() crea el ApplicationContext, registra todos los beans,
     * inicia el servidor web embebido (Tomcat) y expone los endpoints REST configurados.
     * Si ocurre algún error durante el arranque, la JVM termina con un código de error
     * y el mensaje de la excepción se imprime en la salida estándar de errores.
     *
     * @param args Argumentos de línea de comandos pasados al iniciar la aplicación.
     */
    public static void main(String[] args) {
        SpringApplication.run(ECommerceApplication.class, args);
    }
}
