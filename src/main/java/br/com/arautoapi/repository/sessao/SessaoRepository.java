package br.com.arautoapi.repository.sessao;

import br.com.arautoapi.model.dto.sessao.ExpiracaoSessaoDTO;
import br.com.arautoapi.model.entity.sessao.Sessao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SessaoRepository extends JpaRepository<Sessao, UUID> {

    @EntityGraph(attributePaths = "usuario")
    Optional<Sessao> findByToken(String token);

    @Modifying
    @Query("DELETE FROM Sessao s WHERE s.token = :token")
    void deletarPorToken(String token);

    @Modifying
    @Query("UPDATE Sessao s SET s.ultimoUso = :agora WHERE s.id = :id")
    void renovar(UUID id, OffsetDateTime agora);

    @Modifying
    @Query("""
            DELETE FROM Sessao s
            WHERE (s.dataCriacao <= :#{#expiracao.abertaAte} AND s.usuario.id IN (SELECT u.id FROM Usuario u WHERE u.perfil = :#{#expiracao.porteiro}))
            OR (s.ultimoUso <= :#{#expiracao.usadaAte} AND s.usuario.id IN (SELECT u.id FROM Usuario u WHERE u.perfil <> :#{#expiracao.porteiro}))
            """)
    int deletarExpiradas(ExpiracaoSessaoDTO expiracao);
}