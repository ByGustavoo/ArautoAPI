package br.com.arautoapi.repository.bloqueio;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class BloqueioRepositoryTest extends AbstractTest {

    @Autowired
    private BloqueioRepository bloqueioRepository;

    @Test
    void existsByPlacaBuscaAndDesbloqueioEmIsNullTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioRepository.existsByPlacaBuscaAndDesbloqueioEmIsNull("GHT5031"));
    }

    @Test
    void travarTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioRepository.travar());
    }

    @Test
    void findByIdAndDesbloqueioEmIsNullTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioRepository.findByIdAndDesbloqueioEmIsNull(UUID.randomUUID()));
    }

    @Test
    void existsByNomeBuscaAndDesbloqueioEmIsNullTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioRepository.existsByNomeBuscaAndDesbloqueioEmIsNull("edson falcao"));
    }

    @Test
    void findByDesbloqueioEmIsNullOrderByDataCriacaoDescTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioRepository.findByDesbloqueioEmIsNullOrderByDataCriacaoDesc());
    }

    @Test
    void findFirstByPlacaBuscaAndDesbloqueioEmIsNullOrderByDataCriacaoDescTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioRepository.findFirstByPlacaBuscaAndDesbloqueioEmIsNullOrderByDataCriacaoDesc("GHT5031"));
    }
}