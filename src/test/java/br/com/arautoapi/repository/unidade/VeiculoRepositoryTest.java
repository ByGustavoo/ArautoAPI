package br.com.arautoapi.repository.unidade;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class VeiculoRepositoryTest extends AbstractTest {

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Test
    void findAllByOrderByOrdemTest() {
        Assertions.assertDoesNotThrow(() -> veiculoRepository.findAllByOrderByOrdem());
    }

    @Test
    void findByUnidadeOrderByOrdemTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> veiculoRepository.findByUnidadeOrderByOrdem(unidade));
    }

    @Test
    void existsByUnidadeTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> veiculoRepository.existsByUnidade(unidade));
    }

    @Test
    void existsByPlacaBuscaTest() {
        Assertions.assertDoesNotThrow(() -> veiculoRepository.existsByPlacaBusca("QNX3C58"));
    }

    @Test
    void findByIdAndUnidadeTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> veiculoRepository.findByIdAndUnidade(UUID.randomUUID(), unidade));
    }
}