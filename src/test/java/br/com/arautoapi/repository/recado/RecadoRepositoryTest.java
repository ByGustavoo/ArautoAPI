package br.com.arautoapi.repository.recado;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

@SpringBootTest
class RecadoRepositoryTest extends AbstractTest {

    @Autowired
    private RecadoRepository recadoRepository;

    @Test
    void findByResolucaoEmIsNullOrderByDataCriacaoDescTest() {
        Assertions.assertDoesNotThrow(() -> recadoRepository.findByResolucaoEmIsNullOrderByDataCriacaoDesc());
    }

    @Test
    void countByIdInTest() {
        Assertions.assertDoesNotThrow(() -> recadoRepository.countByIdIn(Set.of(UUID.randomUUID())));
    }

    @Test
    void buscarTravandoTest() {
        Assertions.assertDoesNotThrow(() -> recadoRepository.buscarTravando(UUID.randomUUID()));
    }

    @Test
    void findByResolucaoEmGreaterThanEqualOrderByResolucaoEmDescTest() {
        Assertions.assertDoesNotThrow(() -> recadoRepository.findByResolucaoEmGreaterThanEqualOrderByResolucaoEmDesc(OffsetDateTime.now().minusDays(7)));
    }
}