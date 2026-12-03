package br.edu.eventif.repository;

import java.util.Optional;

import br.edu.eventif.entity.Evento;
import br.edu.eventif.enums.StatusEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    Page<Evento> findByStatus(StatusEvento status, Pageable pageable);

    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pageable);

    Page<Evento> findByOrganizadorId(Long organizadorId, Pageable pageable);

    java.util.List<Evento> findByOrganizadorId(Long organizadorId, Sort sort);

    Optional<Evento> findByIdAndOrganizadorId(Long id, Long organizadorId);

    Optional<Evento> findFirstByTituloAndOrganizadorIdOrderByIdAsc(String titulo, Long organizadorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Evento e set e.categoria = null where e.categoria.id = :categoriaId")
    int desassociarCategoria(@Param("categoriaId") Long categoriaId);
}
