package br.edu.eventif.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import br.edu.eventif.entity.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> buscarPorIdParaAlterarPerfis(@Param("id") Long id);

    @Query("select distinct u from Usuario u left join fetch u.perfis where u.id in :ids")
    List<Usuario> buscarComPerfisPorIds(@Param("ids") Collection<Long> ids);
}
