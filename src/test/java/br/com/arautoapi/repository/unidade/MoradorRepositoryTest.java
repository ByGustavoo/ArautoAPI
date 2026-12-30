package br.com.arautoapi.repository.unidade;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MoradorRepositoryTest extends AbstractTest {

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Autowired
    private MoradorRepository moradorRepository;

    @Test
    void findAllByOrderByTitularDescOrdemTest() {
        Assertions.assertDoesNotThrow(() -> moradorRepository.findAllByOrderByTitularDescOrdem());
    }

    @Test
    void findByUnidadeOrderByTitularDescOrdemTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> moradorRepository.findByUnidadeOrderByTitularDescOrdem(unidade));
    }

    @Test
    void existsByUnidadeTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> moradorRepository.existsByUnidade(unidade));
    }
}