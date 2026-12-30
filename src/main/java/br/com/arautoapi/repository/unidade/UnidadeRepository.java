package br.com.arautoapi.repository.unidade;

import br.com.arautoapi.model.entity.unidade.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UnidadeRepository extends JpaRepository<Unidade, UUID> {

    @Query(value = "SELECT CAST(pg_advisory_xact_lock(hashtext('arauto.unidades')) AS TEXT)", nativeQuery = true)
    String travar();

    Optional<Unidade> findByChave(String chave);

    boolean existsByChave(String chave);

    Optional<Unidade> findByRamal(String ramal);
}