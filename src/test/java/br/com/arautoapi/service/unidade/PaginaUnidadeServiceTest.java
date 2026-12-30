package br.com.arautoapi.service.unidade;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PaginaUnidadeServiceTest extends AbstractTest {

    @Autowired
    private PaginaUnidadeService paginaUnidadeService;

    @Test
    void buscarTest() {
        var pagina = paginaUnidadeService.buscar("b-304");

        Assertions.assertFalse(pagina.podeExcluir());
        Assertions.assertEquals(2, pagina.entradas().size());
        Assertions.assertEquals("2304", pagina.unidade().ramal());
        Assertions.assertEquals(1, pagina.encomendasPendentes().size());
        Assertions.assertEquals(1, pagina.encomendasRetiradas().size());
    }
}