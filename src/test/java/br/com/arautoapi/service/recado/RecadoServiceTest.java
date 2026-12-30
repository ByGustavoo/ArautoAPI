package br.com.arautoapi.service.recado;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.CategoriaRecado;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RecadoServiceTest extends AbstractTest {

    @Autowired
    private RecadoService recadoService;

    @Test
    void listarEmAbertoTest() {
        var doMarcos = recadoService.listarEmAberto(logado("Marcos Ribeiro"));
        var daJoana = recadoService.listarEmAberto(logado("Joana Melo"));

        Assertions.assertEquals(3, doMarcos.size());
        Assertions.assertTrue(doMarcos.getFirst().lido());
        Assertions.assertFalse(daJoana.getFirst().lido());
        Assertions.assertEquals("Marcos Ribeiro", doMarcos.getFirst().autor());
        Assertions.assertEquals(CategoriaRecado.SEGURANCA, doMarcos.getFirst().categoria());
    }
}