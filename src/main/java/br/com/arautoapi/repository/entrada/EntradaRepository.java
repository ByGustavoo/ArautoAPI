package br.com.arautoapi.repository.entrada;

import br.com.arautoapi.model.dto.entrada.UltimaEntradaDTO;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.unidade.Unidade;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EntradaRepository extends JpaRepository<Entrada, UUID> {

    boolean existsByUnidade(Unidade unidade);

    @EntityGraph(attributePaths = {"unidade", "porteiro", "autorizacao", "anulacao.por"})
    List<Entrada> findByUnidadeOrderByDataCriacaoDesc(Unidade unidade);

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