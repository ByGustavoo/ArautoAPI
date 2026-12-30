package br.com.arautoapi.repository.sessao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.model.dto.sessao.ExpiracaoSessaoDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.UUID;

@SpringBootTest
class SessaoRepositoryTest extends AbstractTest {

    @Autowired
    private SessaoRepository sessaoRepository;

    @Test
    void findByTokenTest() {
        Assertions.assertDoesNotThrow(() -> sessaoRepository.findByToken("token"));
    }

    @Test
    void deletarPorTokenTest() {
        Assertions.assertDoesNotThrow(() -> sessaoRepository.deletarPorToken("token"));
    }

    @Test
    void renovarTest() {
        Assertions.assertDoesNotThrow(() -> sessaoRepository.renovar(UUID.randomUUID(), OffsetDateTime.now()));
    }

    @Test
    void deletarExpiradasTest() {
        var expiracaoSessaoDTO = new ExpiracaoSessaoDTO(
                PerfilUsuario.PORTEIRO,
                OffsetDateTime.now().minusHours(12),
                OffsetDateTime.now().minusMinutes(30));

        Assertions.assertDoesNotThrow(() -> sessaoRepository.deletarExpiradas(expiracaoSessaoDTO));
    }
}