package br.com.arautoapi.repository.pessoa;

import br.com.arautoapi.model.entity.pessoa.Pessoa;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, UUID> {

    @EntityGraph(attributePaths = "unidade")
    List<Pessoa> findAllByOrderByNomeBusca();

    @EntityGraph(attributePaths = "unidade")
    Optional<Pessoa> findByNomeBusca(String nomeBusca);
}