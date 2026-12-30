package br.com.arautoapi.repository.pessoa;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PessoaRepositoryTest extends AbstractTest {

    @Autowired
    private PessoaRepository pessoaRepository;

    @Test
    void findAllByOrderByNomeBuscaTest() {
        Assertions.assertDoesNotThrow(() -> pessoaRepository.findAllByOrderByNomeBusca());
    }

    @Test
    void findByNomeBuscaTest() {
        Assertions.assertDoesNotThrow(() -> pessoaRepository.findByNomeBusca("edson falcao"));
    }
}