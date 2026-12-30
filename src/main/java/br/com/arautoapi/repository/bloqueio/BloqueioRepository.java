package br.com.arautoapi.repository.bloqueio;

import br.com.arautoapi.model.entity.bloqueio.Bloqueio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BloqueioRepository extends JpaRepository<Bloqueio, UUID> {

    boolean existsByPlacaBuscaAndDesbloqueioEmIsNull(String placaBusca);
}