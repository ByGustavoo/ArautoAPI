package br.com.arautoapi.service.portaria;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.service.recado.RecadoService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PortariaServiceTest extends AbstractTest {

    @Autowired
    private RecadoService recadoService;

    @Autowired
    private PortariaService portariaService;

    @Test
    void buscarPainelTest() {
        var painel = portariaService.buscarPainel(logado("Marcos Ribeiro"));
        var lidos = painel.recadosEmAberto().stream().map(RecadoResponse::lido).toList();

        Assertions.assertEquals(3, lidos.size());
        Assertions.assertEquals(lidos.stream().sorted().toList(), lidos);
        Assertions.assertEquals(14, painel.encomendasPendentes().size());
    }

    @Test
    void buscarResumoTest() {
        var marcos = logado("Marcos Ribeiro");
        var recados = recadoService.listarEmAberto(marcos);
        var resumo = portariaService.buscarResumo(marcos);

        Assertions.assertEquals(3, resumo.recadosEmAberto());
        Assertions.assertEquals(14, resumo.encomendasPendentes());
        Assertions.assertEquals("Marcos Ribeiro", resumo.turnoAtual().porteiro());
        Assertions.assertEquals(recados.getFirst().dataHora(), resumo.recadoMaisNovo());
        Assertions.assertTrue(resumo.encomendasParadas().stream().allMatch(encomenda -> encomenda.diasParada() >= 7));
        Assertions.assertEquals(recados.stream().filter(recado -> !recado.lido()).count(), resumo.recadosNaoLidos());
    }
}