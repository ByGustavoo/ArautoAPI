package br.com.arautoapi.repository.turno;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TurnoRepositoryTest extends AbstractTest {

    @Autowired
    private TurnoRepository turnoRepository;

    @Test
    void travarTest() {
        Assertions.assertDoesNotThrow(() -> turnoRepository.travar());
    }

    @Test
    void findByFimIsNullTest() {
        Assertions.assertDoesNotThrow(() -> turnoRepository.findByFimIsNull());
    }
}