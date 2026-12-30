package br.com.arautoapi.repository.encomenda;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.UUID;

@SpringBootTest
class EncomendaRepositoryTest extends AbstractTest {

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Autowired
    private EncomendaRepository encomendaRepository;

    @Test
    void existsByUnidadeTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> encomendaRepository.existsByUnidade(unidade));
    }

    @Test
    void findByUnidadeAndRetiradaEmIsNullOrderByDataCriacaoTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> encomendaRepository.findByUnidadeAndRetiradaEmIsNullOrderByDataCriacao(unidade));
    }

    @Test
    void findByUnidadeAndRetiradaEmIsNotNullOrderByRetiradaEmDescTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> encomendaRepository.findByUnidadeAndRetiradaEmIsNotNullOrderByRetiradaEmDesc(unidade));
    }

    @Test
    void contarPendentesPorUnidadeTest() {
        Assertions.assertDoesNotThrow(() -> encomendaRepository.contarPendentesPorUnidade());
    }

    @Test
    void findByRetiradaEmIsNullOrderByDataCriacaoTest() {
        Assertions.assertDoesNotThrow(() -> encomendaRepository.findByRetiradaEmIsNullOrderByDataCriacao());
    }

    @Test
    void buscarTravandoTest() {
        Assertions.assertDoesNotThrow(() -> encomendaRepository.buscarTravando(UUID.randomUUID()));
    }

    @Test
    void findByRetiradaEmGreaterThanEqualOrderByRetiradaEmDescTest() {
        Assertions.assertDoesNotThrow(() -> encomendaRepository.findByRetiradaEmGreaterThanEqualOrderByRetiradaEmDesc(OffsetDateTime.now().minusDays(29)));
    }

    @Test
    void countByRetiradaEmGreaterThanEqualTest() {
        Assertions.assertDoesNotThrow(() -> encomendaRepository.countByRetiradaEmGreaterThanEqual(OffsetDateTime.now().minusDays(1)));
    }

    @Test
    void countByDataCriacaoGreaterThanEqualTest() {
        Assertions.assertDoesNotThrow(() -> encomendaRepository.countByDataCriacaoGreaterThanEqual(OffsetDateTime.now().minusDays(1)));
    }

    @Test
    void contarPorUnidadeTest() {
        Assertions.assertDoesNotThrow(() -> encomendaRepository.contarPorUnidade(OffsetDateTime.now().minusDays(1), OffsetDateTime.now()));
    }
}