package br.com.arautoapi.repository.turno;

import br.com.arautoapi.model.entity.turno.Turno;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, UUID> {

    @Query(value = "SELECT CAST(pg_advisory_xact_lock(hashtext('arauto.turnos')) AS TEXT)", nativeQuery = true)
    String travar();

    @EntityGraph(attributePaths = "porteiro")
    Optional<Turno> findByFimIsNull();
}