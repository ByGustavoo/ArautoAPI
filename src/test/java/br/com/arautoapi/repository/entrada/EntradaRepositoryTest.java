package br.com.arautoapi.repository.entrada;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.Set;

@SpringBootTest
class EntradaRepositoryTest extends AbstractTest {

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Autowired
    private EntradaRepository entradaRepository;

    @Test
    void existsByUnidadeTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> entradaRepository.existsByUnidade(unidade));
    }

    @Test
    void findByUnidadeOrderByDataCriacaoDescTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> entradaRepository.findByUnidadeOrderByDataCriacaoDesc(unidade));
    }

    @Test
    void buscarUltimasPorAutorizacaoTest() {
        Assertions.assertDoesNotThrow(() -> entradaRepository.buscarUltimasPorAutorizacao(OffsetDateTime.now()));
    }

    @Test
    void buscarUltimasNegadasPorBloqueioTest() {
        Assertions.assertDoesNotThrow(() -> entradaRepository.buscarUltimasNegadasPorBloqueio());
    }

    @Test
    void buscarNoPeriodoTest() {
        Assertions.assertDoesNotThrow(() -> entradaRepository.buscarNoPeriodo(OffsetDateTime.now().minusDays(1), OffsetDateTime.now()));
    }

    @Test
    void buscarVisitasTest() {
        Assertions.assertDoesNotThrow(() -> entradaRepository.buscarVisitas(Set.of("carlos souza"), Set.of()));
    }

    @Test
    void countBySituacaoAndDataCriacaoGreaterThanEqualTest() {
        Assertions.assertDoesNotThrow(() -> entradaRepository.countBySituacaoAndDataCriacaoGreaterThanEqual(SituacaoDaEntrada.NEGADA, OffsetDateTime.now().minusDays(1)));
    }

    @Test
    void buscarDataDaPrimeiraTest() {
        Assertions.assertDoesNotThrow(() -> entradaRepository.buscarDataDaPrimeira());
    }

    @Test
    void buscarMovimentoTest() {
        Assertions.assertDoesNotThrow(() -> entradaRepository.buscarMovimento(OffsetDateTime.now().minusDays(1), OffsetDateTime.now()));
    }
}