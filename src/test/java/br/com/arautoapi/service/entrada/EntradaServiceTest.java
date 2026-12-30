package br.com.arautoapi.service.entrada;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EntradaServiceTest extends AbstractTest {

    @Autowired
    private EntradaService entradaService;

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Test
    void listarDaUnidadeTest() {
        var entradas = entradaService.listarDaUnidade(unidadeRepository.findByChave("b-304").orElseThrow());

        Assertions.assertEquals(2, entradas.size());
        Assertions.assertNull(entradas.getFirst().anulacao());
        Assertions.assertNull(entradas.getFirst().autorizacao());
        Assertions.assertEquals("304", entradas.getFirst().unidade().apartamento());
        Assertions.assertEquals("Marcos Ribeiro", entradas.getFirst().porteiro());
    }
}