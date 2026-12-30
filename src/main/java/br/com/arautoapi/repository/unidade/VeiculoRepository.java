package br.com.arautoapi.repository.unidade;

import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.unidade.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, UUID> {

    List<Veiculo> findAllByOrderByOrdem();

    List<Veiculo> findByUnidadeOrderByOrdem(Unidade unidade);

    boolean existsByUnidade(Unidade unidade);

    boolean existsByPlacaBusca(String placaBusca);

    Optional<Veiculo> findByIdAndUnidade(UUID id, Unidade unidade);
}