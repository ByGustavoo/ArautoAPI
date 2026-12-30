package br.com.arautoapi.repository.acao;

import br.com.arautoapi.model.entity.acao.Acao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AcaoRepository extends JpaRepository<Acao, UUID> {

    @EntityGraph(attributePaths = "usuario")
    @Query("SELECT a FROM Acao a WHERE a.dataCriacao >= :inicio AND a.dataCriacao < :fim ORDER BY a.dataCriacao DESC")
    List<Acao> buscarNoPeriodo(OffsetDateTime inicio, OffsetDateTime fim);
}