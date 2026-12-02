package br.edu.eventif;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Ponto de entrada da aplicação eventIF.
 *
 * <p>Este esqueleto configura apenas a base tecnológica (Spring Boot, MVC,
 * Thymeleaf, JPA, Security, MySQL). Os requisitos funcionais RF01–RF14 ainda
 * não estão implementados.</p>
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class EventIfApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventIfApplication.class, args);
    }
}
