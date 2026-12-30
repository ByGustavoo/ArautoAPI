package br.com.arautoapi.repository.encomenda;

import br.com.arautoapi.model.dto.unidade.TotalDaUnidadeDTO;
import br.com.arautoapi.model.entity.encomenda.Encomenda;
import br.com.arautoapi.model.entity.unidade.Unidade;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EncomendaRepository extends JpaRepository<Encomenda, UUID> {

    boolean existsByUnidade(Unidade unidade);

    int countByRetiradaEmGreaterThanEqual(OffsetDateTime inicio);

    int countByDataCriacaoGreaterThanEqual(OffsetDateTime inicio);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Encomenda e WHERE e.id = :id")
    Optional<Encomenda> buscarTravando(UUID id);

    @EntityGraph(attributePaths = {"unidade", "recebidaPor", "entreguePor"})
    List<Encomenda> findByRetiradaEmGreaterThanEqualOrderByRetiradaEmDesc(OffsetDateTime inicio);

    @EntityGraph(attributePaths = {"unidade", "recebidaPor"})
    List<Encomenda> findByRetiradaEmIsNullOrderByDataCriacao();

    @EntityGraph(attributePaths = {"unidade", "recebidaPor"})
    List<Encomenda> findByUnidadeAndRetiradaEmIsNullOrderByDataCriacao(Unidade unidade);

    @EntityGraph(attributePaths = {"unidade", "recebidaPor", "entreguePor"})
    List<Encomenda> findByUnidadeAndRetiradaEmIsNotNullOrderByRetiradaEmDesc(Unidade unidade);

    @Query("""
            SELECT new br.com.arautoapi.model.dto.unidade.TotalDaUnidadeDTO(e.unidade.id, COUNT(e))
            FROM Encomenda e
            WHERE e.retiradaEm IS NULL
            GROUP BY e.unidade.id
            """)
    List<TotalDaUnidadeDTO> contarPendentesPorUnidade();

    @Query("""
            SELECT new br.com.arautoapi.model.dto.unidade.TotalDaUnidadeDTO(e.unidade.id, COUNT(e))
            FROM Encomenda e
            WHERE e.dataCriacao >= :inicio AND e.dataCriacao < :fim
            GROUP BY e.unidade.id
            """)
    List<TotalDaUnidadeDTO> contarPorUnidade(OffsetDateTime inicio, OffsetDateTime fim);
}