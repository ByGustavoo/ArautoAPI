package br.com.arautoapi.repository.recado;

import br.com.arautoapi.model.entity.recado.Recado;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface RecadoRepository extends JpaRepository<Recado, UUID> {

    long countByIdIn(Set<UUID> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Recado r WHERE r.id = :id")
    Optional<Recado> buscarTravando(UUID id);

    @EntityGraph(attributePaths = "autor")
    List<Recado> findByResolucaoEmIsNullOrderByDataCriacaoDesc();

    @EntityGraph(attributePaths = {"autor", "resolucao.por"})
    List<Recado> findByResolucaoEmGreaterThanEqualOrderByResolucaoEmDesc(OffsetDateTime inicio);
}