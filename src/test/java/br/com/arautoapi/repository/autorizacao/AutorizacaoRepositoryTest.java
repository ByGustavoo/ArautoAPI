package br.com.arautoapi.repository.autorizacao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AutorizacaoRepositoryTest extends AbstractTest {

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Autowired
    private AutorizacaoRepository autorizacaoRepository;

    @Test
    void existsByUnidadeTest() {
        var unidade = unidadeRepository.findByChave("b-304").orElseThrow();

        Assertions.assertDoesNotThrow(() -> autorizacaoRepository.existsByUnidade(unidade));
    }
}