package br.com.arautoapi.repository.usuario;

import br.com.arautoapi.model.entity.usuario.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    @Query(value = "SELECT CAST(pg_advisory_xact_lock(hashtext('arauto.usuarios')) AS TEXT)", nativeQuery = true)
    String travar();

    List<Usuario> findByAtivoTrueOrderByOrdem();

    @EntityGraph(attributePaths = "nomesAnteriores")
    List<Usuario> findAllComNomesAnterioresBy();

    @EntityGraph(attributePaths = {"cadastradoPor", "desativacao.por"})
    List<Usuario> findAllByOrderByAtivoDescPerfilDescOrdem();

    Optional<Usuario> findByIdAndAtivoTrue(UUID id);
}