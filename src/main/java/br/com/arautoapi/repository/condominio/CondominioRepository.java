package br.com.arautoapi.repository.condominio;

import br.com.arautoapi.model.entity.condominio.Condominio;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CondominioRepository extends JpaRepository<Condominio, UUID> {

    @Query(value = "SELECT CAST(pg_advisory_xact_lock(hashtext('arauto.condominio')) AS TEXT)", nativeQuery = true)
    String travar();

    @EntityGraph(attributePaths = {"cadastradoPor", "mudanca.por"})
    Optional<Condominio> findFirstBy();
}