package br.com.arautoapi.repository.sessao;

import br.com.arautoapi.model.entity.sessao.TentativaLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;

@Repository
public interface TentativaLoginRepository extends JpaRepository<TentativaLogin, String> {

    @Query(value = "SELECT CAST(pg_advisory_xact_lock(hashtext('arauto.login.' || :usuario)) AS TEXT)", nativeQuery = true)
    String travar(String usuario);

    @Modifying
    @Query("DELETE FROM TentativaLogin t WHERE t.dataAtualizacao < :limite")
    int deletarAnterioresA(OffsetDateTime limite);
}