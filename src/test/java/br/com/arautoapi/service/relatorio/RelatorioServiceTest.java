package br.com.arautoapi.service.relatorio;

import br.com.arautoapi.config.AbstractMovimentoTest;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.relatorio.EntradasPorDiaResponse;
import br.com.arautoapi.model.dto.relatorio.TotalDaUnidadeResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class RelatorioServiceTest extends AbstractMovimentoTest {

    @Autowired
    private RelatorioService relatorioService;

    @Test
    void buscarTest() {
        var b304 = new EnderecoUnidadeRequest("B", "304", null);
        var a102 = new EnderecoUnidadeRequest("A", "102", null);
        var casa08 = new EnderecoUnidadeRequest(null, null, "08");
        entrar(TipoPessoa.VISITANTE, casa08, inicioDe(3));
        entrar(TipoPessoa.VISITANTE, a102, inicioDe(1));
        entrar(TipoPessoa.ENTREGADOR, b304, inicioDe(1));
        entrar(TipoPessoa.ENTREGADOR, b304, inicioDe(0).minusSeconds(1));
        entrar(TipoPessoa.ENTREGADOR, casa08, inicioDe(3).minusSeconds(1));
        negar("Edson Falcão", inicioDe(2));
        receber(casa08, inicioDe(2));
        receber(casa08, inicioDe(0));

        var relatorio = relatorioService.buscar(periodo(3, 1));

        Assertions.assertEquals(List.of(1, 0, 1), relatorio.entradasPorDia().stream().map(EntradasPorDiaResponse::visitantes).toList());
        Assertions.assertEquals(List.of(0, 0, 2), relatorio.entradasPorDia().stream().map(EntradasPorDiaResponse::entregadores).toList());
        Assertions.assertEquals(List.of(2, 1, 1), relatorio.visitasPorUnidade().stream().map(TotalDaUnidadeResponse::total).toList());
        Assertions.assertEquals("Renata Dias", relatorio.visitasPorUnidade().getFirst().titular());
        Assertions.assertEquals("102", relatorio.visitasPorUnidade().get(1).unidade().apartamento());
        Assertions.assertEquals("08", relatorio.visitasPorUnidade().getLast().unidade().casa());
        Assertions.assertEquals(1, relatorio.encomendasPorUnidade().size());
        Assertions.assertEquals(1, relatorio.encomendasPorUnidade().getFirst().total());
    }
}