package br.com.arautoapi.repository.unidade;

import br.com.arautoapi.model.entity.unidade.Morador;
import br.com.arautoapi.model.entity.unidade.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MoradorRepository extends JpaRepository<Morador, UUID> {

    List<Morador> findAllByOrderByTitularDescOrdem();

    List<Morador> findByUnidadeOrderByTitularDescOrdem(Unidade unidade);

    boolean existsByUnidade(Unidade unidade);
}