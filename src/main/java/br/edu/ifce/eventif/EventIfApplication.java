package br.edu.ifce.eventif;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class EventIfApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventIfApplication.class, args);
    }
}
