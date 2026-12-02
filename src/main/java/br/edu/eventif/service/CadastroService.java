package br.edu.eventif.service;

import br.edu.eventif.dto.CadastroForm;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.exception.EmailJaCadastradoException;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;

@Service
@Validated
public class CadastroService {

    private final UsuarioRepository usuarios;
    private final PerfilRepository perfis;
    private final PasswordEncoder passwordEncoder;

    public CadastroService(UsuarioRepository usuarios, PerfilRepository perfis, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.perfis = perfis;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void cadastrar(@Valid CadastroForm form) {
        String email = form.getEmail();
        if (usuarios.findByEmail(email).isPresent()) {
            throw new EmailJaCadastradoException();
        }

        Perfil participante = perfis.findByNome(Perfil.PARTICIPANTE)
                .orElseThrow(() -> new IllegalStateException("O perfil de participante não foi inicializado."));
        Usuario usuario = new Usuario(form.getNome().strip(), email, passwordEncoder.encode(form.getSenha()), true);
        usuario.adicionarPerfil(participante);

        try {
            // O ID gerado por IDENTITY força o INSERT de Usuario já no save.
            usuarios.save(usuario);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && ("23505".equals(violation.getSQLState()) || violation.getErrorCode() == 1062)) {
                // No INSERT de Usuario, o e-mail é a única chave única informada pelo cadastro.
                throw new EmailJaCadastradoException(exception);
            }
            throw exception;
        }
    }
}
