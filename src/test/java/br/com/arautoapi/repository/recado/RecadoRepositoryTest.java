package br.com.arautoapi.repository.recado;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RecadoRepositoryTest extends AbstractTest {

    @Autowired
    private RecadoRepository recadoRepository;

    @Test
    void findByResolucaoEmIsNullOrderByDataCriacaoDescTest() {
        Assertions.assertDoesNotThrow(() -> recadoRepository.findByResolucaoEmIsNullOrderByDataCriacaoDesc());
    }
}