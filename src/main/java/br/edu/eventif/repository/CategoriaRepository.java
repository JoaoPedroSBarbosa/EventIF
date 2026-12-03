package br.edu.eventif.repository;

import java.util.Optional;

import br.edu.eventif.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findFirstByNomeOrderByIdAsc(String nome);
}
