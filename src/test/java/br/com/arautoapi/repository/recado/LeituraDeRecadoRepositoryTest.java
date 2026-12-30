package br.com.arautoapi.repository.recado;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@SpringBootTest
class LeituraDeRecadoRepositoryTest extends AbstractTest {

    @Autowired
    private LeituraDeRecadoRepository leituraDeRecadoRepository;

    @Test
    void buscarIdsLidosTest() {
        Assertions.assertDoesNotThrow(() -> leituraDeRecadoRepository.buscarIdsLidos(UUID.randomUUID(), List.of()));
    }

    @Test
    void salvarQueFaltamTest() {
        Assertions.assertDoesNotThrow(() -> leituraDeRecadoRepository.salvarQueFaltam(UUID.randomUUID(), Set.of(UUID.randomUUID())));
    }
}