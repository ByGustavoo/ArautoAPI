package br.com.arautoapi.repository.sessao;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;

@SpringBootTest
class TentativaLoginRepositoryTest extends AbstractTest {

    @Autowired
    private TentativaLoginRepository tentativaLoginRepository;

    @Test
    void travarTest() {
        Assertions.assertDoesNotThrow(() -> tentativaLoginRepository.travar("marcos.ribeiro"));
    }

    @Test
    void deletarAnterioresATest() {
        Assertions.assertDoesNotThrow(() -> tentativaLoginRepository.deletarAnterioresA(OffsetDateTime.now().minusDays(1)));
    }
}