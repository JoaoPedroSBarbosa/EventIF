package br.edu.if.eventif.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuração provisória de segurança.
 *
 * <p>Este esqueleto apenas conecta o Spring Security 6 com autenticação por
 * formulário (login padrão em {@code /login}), conforme restrição tecnológica.
 * A política real de autorização por perfil depende do detalhamento de RF01,
 * RF02 e RF04, e deverá ser implementada junto com a camada de usuários. Por
 * isso, todas as requisições estão liberadas neste momento.</p>
 *
 * <p><strong>PENDENTE:</strong> substituir a liberação total por regras de
 * autorização efetivas quando os requisitos de acesso forem detalhados.</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .formLogin(Customizer.withDefaults());
        return http.build();
    }
}