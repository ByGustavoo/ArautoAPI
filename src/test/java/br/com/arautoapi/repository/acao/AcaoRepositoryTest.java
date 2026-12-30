package br.com.arautoapi.repository.acao;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;

@SpringBootTest
class AcaoRepositoryTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Test
    void buscarNoPeriodoTest() {
        Assertions.assertDoesNotThrow(() -> acaoRepository.buscarNoPeriodo(OffsetDateTime.now().minusDays(1), OffsetDateTime.now()));
    }
}