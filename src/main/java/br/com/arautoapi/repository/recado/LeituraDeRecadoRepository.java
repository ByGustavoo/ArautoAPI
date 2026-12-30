package br.com.arautoapi.repository.recado;

import br.com.arautoapi.model.entity.recado.LeituraDeRecado;
import br.com.arautoapi.model.entity.recado.Recado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface LeituraDeRecadoRepository extends JpaRepository<LeituraDeRecado, UUID> {

    @Query("SELECT l.recado.id FROM LeituraDeRecado l WHERE l.usuario.id = :idUsuario AND l.recado IN :recados")
    Set<UUID> buscarIdsLidos(UUID idUsuario, List<Recado> recados);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            INSERT INTO arauto.leituras_de_recados (id_recado, id_usuario)
            SELECT r.id, :idUsuario FROM arauto.recados r WHERE r.id IN (:idsDosRecados)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    void salvarQueFaltam(UUID idUsuario, Set<UUID> idsDosRecados);
}