package br.com.arautoapi.repository.condominio;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CondominioRepositoryTest extends AbstractTest {

    @Autowired
    private CondominioRepository condominioRepository;

    @Test
    void travarTest() {
        Assertions.assertDoesNotThrow(() -> condominioRepository.travar());
    }

    @Test
    void findFirstByTest() {
        Assertions.assertDoesNotThrow(() -> condominioRepository.findFirstBy());
    }
}