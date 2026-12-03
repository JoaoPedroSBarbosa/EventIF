package br.edu.eventif.repository;

import java.util.List;

import br.edu.eventif.entity.Atividade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByEventoId(Long eventoId);

    List<Atividade> findByEventoId(Long eventoId, Sort sort);

    boolean existsByEventoId(Long eventoId);
}
