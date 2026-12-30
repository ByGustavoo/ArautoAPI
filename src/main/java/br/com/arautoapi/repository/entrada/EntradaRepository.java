package br.com.arautoapi.repository.entrada;

import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.model.dto.entrada.MovimentoDTO;
import br.com.arautoapi.model.dto.entrada.UltimaEntradaDTO;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.unidade.Unidade;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface EntradaRepository extends JpaRepository<Entrada, UUID> {

    boolean existsByUnidade(Unidade unidade);

    int countBySituacaoAndDataCriacaoGreaterThanEqual(SituacaoDaEntrada situacao, OffsetDateTime inicio);

    @EntityGraph(attributePaths = {"unidade", "porteiro", "autorizacao", "anulacao.por"})
    List<Entrada> findByUnidadeOrderByDataCriacaoDesc(Unidade unidade);

    @EntityGraph(attributePaths = {"unidade", "porteiro", "autorizacao", "anulacao.por"})
    @Query("SELECT e FROM Entrada e WHERE e.dataCriacao >= :inicio AND e.dataCriacao < :fim ORDER BY e.dataCriacao DESC")
    List<Entrada> buscarNoPeriodo(OffsetDateTime inicio, OffsetDateTime fim);

    @Query("SELECT MIN(e.dataCriacao) FROM Entrada e")
    Optional<OffsetDateTime> buscarDataDaPrimeira();

    @Query("""
            SELECT new br.com.arautoapi.model.dto.entrada.MovimentoDTO(e.dataCriacao, e.nome, e.tipo, e.situacao, e.unidade.id)
            FROM Entrada e
            WHERE e.dataCriacao >= :inicio AND e.dataCriacao < :fim
            ORDER BY e.dataCriacao DESC
            """)
    List<MovimentoDTO> buscarMovimento(OffsetDateTime inicio, OffsetDateTime fim);

    @EntityGraph(attributePaths = {"unidade", "porteiro"})
    @Query("""
            SELECT e FROM Entrada e
            LEFT JOIN e.unidade u
            WHERE e.situacao <> ANULADA
              AND (e.nomeBusca IN :nomes OR u.chave IN :chaves)
            ORDER BY e.dataCriacao DESC
            """)
    List<Entrada> buscarVisitas(Set<String> nomes, Set<String> chaves);

    @Query("""
            SELECT new br.com.arautoapi.model.dto.entrada.UltimaEntradaDTO(e.autorizacao.id, MAX(e.dataCriacao))
            FROM Entrada e
            WHERE e.situacao = REGISTRADA
              AND e.dataCriacao >= :inicio
              AND e.autorizacao IS NOT NULL
            GROUP BY e.autorizacao.id
            """)
    List<UltimaEntradaDTO> buscarUltimasPorAutorizacao(OffsetDateTime inicio);

    @Query("""
            SELECT new br.com.arautoapi.model.dto.entrada.UltimaEntradaDTO(b.id, MAX(e.dataCriacao))
            FROM Bloqueio b
            JOIN Entrada e ON e.placaBusca = b.placaBusca OR e.nomeBusca = b.nomeBusca
            WHERE b.desbloqueio.em IS NULL
              AND e.situacao = NEGADA
              AND e.dataCriacao >= CAST(sql('date_trunc(''day'', ?, ''America/Sao_Paulo'')', b.dataCriacao) AS OffsetDateTime)
            GROUP BY b.id
            """)
    List<UltimaEntradaDTO> buscarUltimasNegadasPorBloqueio();
}