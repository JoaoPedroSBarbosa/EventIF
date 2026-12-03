package br.edu.eventif.repository;

import java.util.List;

import br.edu.eventif.entity.Atividade;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByEventoId(Long eventoId);

    List<Atividade> findByEventoId(Long eventoId, Sort sort);

    long countByEventoId(Long eventoId);

    boolean existsByEventoId(Long eventoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Atividade a where a.id = :atividadeId")
    java.util.Optional<Atividade> buscarPorIdParaAlteracao(@Param("atividadeId") Long atividadeId);
}
