package br.com.arautoapi.repository.entrada;

import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.unidade.Unidade;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EntradaRepository extends JpaRepository<Entrada, UUID> {

    boolean existsByUnidade(Unidade unidade);

    @EntityGraph(attributePaths = {"unidade", "porteiro", "autorizacao", "anulacao.por"})
    List<Entrada> findByUnidadeOrderByDataCriacaoDesc(Unidade unidade);
}