package br.com.arautoapi.repository.unidade;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class UnidadeRepositoryTest extends AbstractTest {

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Test
    void travarTest() {
        Assertions.assertDoesNotThrow(() -> unidadeRepository.travar());
    }

    @Test
    void findByChaveTest() {
        Assertions.assertDoesNotThrow(() -> unidadeRepository.findByChave("b-304"));
    }

    @Test
    void existsByChaveTest() {
        Assertions.assertDoesNotThrow(() -> unidadeRepository.existsByChave("b-304"));
    }

    @Test
    void findByRamalTest() {
        Assertions.assertDoesNotThrow(() -> unidadeRepository.findByRamal("2304"));
    }
}