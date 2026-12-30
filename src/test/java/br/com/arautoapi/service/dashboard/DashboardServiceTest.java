package br.com.arautoapi.service.dashboard;

import br.com.arautoapi.config.AbstractMovimentoTest;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.dashboard.PeriodoAnteriorResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.service.relatorio.RelatorioService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.stream.IntStream;

@SpringBootTest
class DashboardServiceTest extends AbstractMovimentoTest {

    private static final EnderecoUnidadeRequest UNIDADE = new EnderecoUnidadeRequest("B", "304", null);

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private RelatorioService relatorioService;

    @Test
    void buscarTest() {
        entrar(TipoPessoa.VISITANTE, UNIDADE, inicioDe(0));
        entrar(TipoPessoa.VISITANTE, UNIDADE, inicioDe(1));
        entrar(TipoPessoa.VISITANTE, UNIDADE, inicioDe(4));
        negar("Edson Falcão", inicioDe(1).plusHours(9));
        negar("Rogério Tavares", inicioDe(2));
        negar("Nilton Barreto", inicioDe(3));
        receber(UNIDADE, inicioDe(60));

        var dashboard = dashboardService.buscar(periodo(2, 1));

        Assertions.assertEquals(1, dashboard.entradasDeHoje());
        Assertions.assertEquals(2, dashboard.entradasNegadas());
        Assertions.assertEquals(1, dashboard.encomendasPendentes().size());
        Assertions.assertEquals("Edson Falcão", dashboard.ultimaNegada().nome());
        Assertions.assertEquals(new PeriodoAnteriorResponse(1, 1), dashboard.periodoAnterior());
        Assertions.assertEquals(relatorioService.buscar(periodo(2, 1)).entradasPorDia(), dashboard.entradasPorDia());
        Assertions.assertNull(dashboardService.buscar(periodo(0, 0)).ultimaNegada());
    }

    @Test
    void buscarPeriodoAnteriorTest() {
        Assertions.assertNotNull(dashboardService.buscar(periodo(44, 0)).periodoAnterior());
        Assertions.assertNull(dashboardService.buscar(periodo(45, 0)).periodoAnterior());
        Assertions.assertNull(dashboardService.buscar(periodo(89, 0)).periodoAnterior());
    }

    @Test
    void buscarNormalTest() {
        Assertions.assertEquals(0, normal());

        entrar(TipoPessoa.VISITANTE, UNIDADE, inicioDe(0));
        Assertions.assertEquals(0, normal());

        IntStream.range(0, 3).forEach(vez -> entrar(TipoPessoa.VISITANTE, UNIDADE, inicioDe(2)));
        Assertions.assertEquals(2, normal());

        entrar(TipoPessoa.VISITANTE, UNIDADE, inicioDe(60));
        Assertions.assertEquals(0, normal());
    }

    @Test
    void buscarNormalSoAteEstaHoraTest() {
        var agora = OffsetDateTime.now();
        entrar(TipoPessoa.VISITANTE, UNIDADE, agora.minusDays(1));
        entrar(TipoPessoa.VISITANTE, UNIDADE, inicioDe(0).minusSeconds(1));

        Assertions.assertEquals(1, normal());
    }

    private int normal() {
        return dashboardService.buscar(periodo(0, 0)).normalAteEstaHora();
    }
}