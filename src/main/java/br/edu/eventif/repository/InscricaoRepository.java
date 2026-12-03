package br.edu.eventif.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.List;

import br.edu.eventif.dto.CertificadoView;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.dto.InscricoesAtivasPorAtividade;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    Optional<Inscricao> findByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    long countByAtividadeIdAndStatus(Long atividadeId, StatusInscricao status);

    @Query("select i from Inscricao i join fetch i.usuario where i.atividade.id = :atividadeId "
            + "and i.status = :status order by i.usuario.nome")
    List<Inscricao> listarPorAtividadeEStatus(@Param("atividadeId") Long atividadeId,
            @Param("status") StatusInscricao status);

    @Query("select i from Inscricao i join fetch i.atividade a join fetch a.evento "
            + "where i.usuario.id = :usuarioId order by i.dataHora desc")
    List<Inscricao> listarDoParticipante(@Param("usuarioId") Long usuarioId);

    @Query("select new br.edu.eventif.dto.InscricoesAtivasPorAtividade(i.atividade.id, count(i.id)) "
            + "from Inscricao i where i.atividade.id in :atividadeIds and i.status = :status "
            + "group by i.atividade.id")
    List<InscricoesAtivasPorAtividade> contarAtivasPorAtividadeIds(
            @Param("atividadeIds") Collection<Long> atividadeIds,
            @Param("status") StatusInscricao status);

    @Query("""
            select new br.edu.eventif.dto.CertificadoView(u.nome, e.titulo, sum(a.cargaHoraria))
            from Inscricao i join i.usuario u join i.atividade a join a.evento e
            where e.id = :eventoId and e.status = :statusEvento
                and u.email = :emailParticipante and i.status = :statusInscricao and i.presente = true
            group by u.id, u.nome, e.id, e.titulo
            """)
    Optional<CertificadoView> consultarCertificado(@Param("eventoId") Long eventoId,
            @Param("emailParticipante") String emailParticipante, @Param("statusEvento") StatusEvento statusEvento,
            @Param("statusInscricao") StatusInscricao statusInscricao);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Inscricao i where i.atividade.id in :atividadeIds")
    int excluirPorAtividadeIds(@Param("atividadeIds") Collection<Long> atividadeIds);
}
