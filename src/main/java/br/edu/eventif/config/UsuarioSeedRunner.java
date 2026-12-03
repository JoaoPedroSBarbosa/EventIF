package br.edu.eventif.config;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import br.edu.eventif.util.EmailNormalizer;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@Order(1)
public class UsuarioSeedRunner implements ApplicationRunner {

    private final UsuarioRepository usuarios;
    private final PerfilRepository perfis;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public UsuarioSeedRunner(UsuarioRepository usuarios, PerfilRepository perfis,
            PasswordEncoder passwordEncoder, Environment environment) {
        this.usuarios = usuarios;
        this.perfis = perfis;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String adminEmail = EmailNormalizer.normalize(requiredProperty("ADMIN_EMAIL"));
        boolean demo = environment.matchesProfiles("dev");
        String participanteEmail = demo ? demoEmail("DEMO_PARTICIPANTE_EMAIL", "participante@eventif.local") : null;
        String organizadorEmail = demo ? demoEmail("DEMO_ORGANIZADOR_EMAIL", "organizador@eventif.local") : null;
        if (demo && (adminEmail.equals(participanteEmail) || adminEmail.equals(organizadorEmail)
                || participanteEmail.equals(organizadorEmail))) {
            throw new IllegalStateException(
                    "ADMIN_EMAIL, DEMO_PARTICIPANTE_EMAIL e DEMO_ORGANIZADOR_EMAIL devem ser distintos.");
        }

        Perfil admin = ensurePerfil(Perfil.ADMIN);
        Perfil participante = ensurePerfil(Perfil.PARTICIPANTE);
        Perfil organizador = ensurePerfil(Perfil.ORGANIZADOR);

        ensureAdmin(adminEmail, admin);
        if (demo) {
            ensureDemoUser(participanteEmail, "Participante de Teste", participante);
            ensureDemoUser(organizadorEmail, "Organizador de Teste", organizador);
        }
    }

    private Perfil ensurePerfil(String nome) {
        return perfis.findByNome(nome).orElseGet(() -> perfis.save(new Perfil(nome)));
    }

    private void ensureAdmin(String email, Perfil perfil) {
        usuarios.findByEmail(email).ifPresentOrElse(usuario -> {
            boolean admin = usuario.getPerfis().stream()
                    .anyMatch(atual -> Perfil.ADMIN.equals(atual.getNome()));
            if (!admin) {
                throw new IllegalStateException("ADMIN_EMAIL já pertence a uma conta sem ROLE_ADMIN.");
            }
        }, () -> createUser(email, requiredProperty("ADMIN_NAME"), "ADMIN_PASSWORD", perfil));
    }

    private void ensureDemoUser(String email, String nome, Perfil perfil) {
        if (usuarios.findByEmail(email).isEmpty()) {
            createUser(email, nome, "DEMO_USERS_PASSWORD", perfil);
        }
    }

    private void createUser(String email, String nome, String passwordProperty, Perfil perfil) {
        String senha = requiredProperty(passwordProperty);
        if (senha.length() < 8) {
            throw new IllegalStateException(passwordProperty + " deve ter pelo menos 8 caracteres (RN-L07).");
        }
        Usuario usuario = new Usuario(nome, email, passwordEncoder.encode(senha), true);
        usuario.adicionarPerfil(perfil);
        usuarios.save(usuario);
    }

    private String demoEmail(String property, String defaultEmail) {
        String email = environment.getProperty(property, defaultEmail);
        if (!StringUtils.hasText(email)) {
            throw new IllegalStateException("Defina um e-mail não vazio em " + property + ".");
        }
        return EmailNormalizer.normalize(email);
    }

    private String requiredProperty(String name) {
        String value = environment.getProperty(name);
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException("Defina " + name + " para a inicialização de usuários do EventIF.");
        }
        return value;
    }
}
