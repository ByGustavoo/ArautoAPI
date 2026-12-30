package br.com.arautoapi.repository.autorizacao;

import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.unidade.Unidade;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AutorizacaoRepository extends JpaRepository<Autorizacao, UUID> {

    boolean existsByUnidade(Unidade unidade);

    Optional<Autorizacao> findByIdAndCancelamentoEmIsNull(UUID id);

    @EntityGraph(attributePaths = {"unidade", "registradaPor", "alteracao.por"})
    @Query("""
            SELECT a FROM Autorizacao a
            WHERE a.cancelamento.em IS NULL
              AND (a.validade.tipo = DIAS_DA_SEMANA OR a.validade.dia >= :hoje OR a.validade.fim >= :hoje)
            ORDER BY a.dataCriacao DESC
            """)
    List<Autorizacao> buscarNaoTerminadas(LocalDate hoje);
}