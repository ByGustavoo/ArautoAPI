package br.com.arautoapi.repository.autorizacao;

import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.unidade.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AutorizacaoRepository extends JpaRepository<Autorizacao, UUID> {

    boolean existsByUnidade(Unidade unidade);
}