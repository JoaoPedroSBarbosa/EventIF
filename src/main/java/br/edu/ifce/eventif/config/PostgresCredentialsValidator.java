package br.edu.ifce.eventif.config;

import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.util.StringUtils;

@Order(ConfigDataEnvironmentPostProcessor.ORDER + 1)
public class PostgresCredentialsValidator implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (environment.matchesProfiles("test")) {
            return;
        }

        List<String> missingVariables = List.of("EVENTIF_DB_USER", "EVENTIF_DB_PASSWORD").stream()
                .filter(name -> !StringUtils.hasText(environment.getProperty(name)))
                .toList();

        if (!missingVariables.isEmpty()) {
            throw new IllegalStateException(
                    "Defina as variáveis de ambiente obrigatórias do PostgreSQL com valores não vazios: "
                            + String.join(", ", missingVariables));
        }
    }
}
