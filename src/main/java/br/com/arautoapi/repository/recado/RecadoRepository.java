package br.com.arautoapi.repository.recado;

import br.com.arautoapi.model.entity.recado.Recado;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecadoRepository extends JpaRepository<Recado, UUID> {

    @EntityGraph(attributePaths = "autor")
    List<Recado> findByResolucaoEmIsNullOrderByDataCriacaoDesc();
}