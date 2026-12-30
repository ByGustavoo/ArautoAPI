package br.com.arautoapi.repository.bloqueio;

import br.com.arautoapi.model.entity.bloqueio.Bloqueio;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BloqueioRepository extends JpaRepository<Bloqueio, UUID> {

    @Query(value = "SELECT CAST(pg_advisory_xact_lock(hashtext('arauto.bloqueios')) AS TEXT)", nativeQuery = true)
    String travar();

    Optional<Bloqueio> findByIdAndDesbloqueioEmIsNull(UUID id);

    boolean existsByNomeBuscaAndDesbloqueioEmIsNull(String nomeBusca);

    Optional<Bloqueio> findFirstByPlacaBuscaAndDesbloqueioEmIsNullOrderByDataCriacaoDesc(String placaBusca);

    boolean existsByPlacaBuscaAndDesbloqueioEmIsNull(String placaBusca);

    @EntityGraph(attributePaths = "bloqueadoPor")
    List<Bloqueio> findByDesbloqueioEmIsNullOrderByDataCriacaoDesc();
}