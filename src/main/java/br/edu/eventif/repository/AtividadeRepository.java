package br.edu.eventif.repository;

import java.util.List;

import br.edu.eventif.entity.Atividade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByEventoId(Long eventoId);

    boolean existsByEventoId(Long eventoId);
}
