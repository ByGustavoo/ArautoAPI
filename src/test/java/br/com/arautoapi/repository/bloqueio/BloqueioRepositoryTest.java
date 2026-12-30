package br.com.arautoapi.repository.bloqueio;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BloqueioRepositoryTest extends AbstractTest {

    @Autowired
    private BloqueioRepository bloqueioRepository;

    @Test
    void existsByPlacaBuscaAndDesbloqueioEmIsNullTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioRepository.existsByPlacaBuscaAndDesbloqueioEmIsNull("GHT5031"));
    }
}