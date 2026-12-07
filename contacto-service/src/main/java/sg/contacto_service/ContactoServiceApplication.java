package sg.contacto_service;



import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * Clase de arranque del microservicio contacto; configura y ejecuta el contexto de Spring Boot.
 */

@SpringBootApplication
public class ContactoServiceApplication {
    // Punto de entrada que inicia la aplicación Spring Boot de este microservicio.
    public static void main(String[] args) {
        SpringApplication.run(ContactoServiceApplication.class, args);
    }
}
