package br.com.arautoapi.service.unidade;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.PlacaBloqueadaException;
import br.com.arautoapi.exceptions.PlacaRepetidaException;
import br.com.arautoapi.exceptions.VeiculoNaoEncontradoException;
import br.com.arautoapi.model.dto.unidade.VeiculoRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.bloqueio.BloqueioRepository;
import br.com.arautoapi.repository.unidade.VeiculoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class VeiculoServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private VeiculoService veiculoService;

    @Autowired
    private UnidadeService unidadeService;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private BloqueioRepository bloqueioRepository;

    @BeforeEach
    void setUp() {
        acaoRepository.deleteAll();
    }

    @Test
    void salvarTest() {
        var unidade = veiculoService.salvar("b-304", new VeiculoRequest("ABC-1234", "Fiat Argo", "branco"), logado("Helena Prado"));

        Assertions.assertEquals("ABC-1234", unidade.veiculos().getLast().placa());
        conferirAcao("Adicionou o veículo", "ABC-1234");
    }

    @Test
    void salvarRecusadoTest() {
        var helena = logado("Helena Prado");

        Assertions.assertThrows(PlacaRepetidaException.class, () -> veiculoService.salvar("b-304", new VeiculoRequest("FZK9012", "Fiat Argo", "branco"), helena));
        Assertions.assertThrows(PlacaBloqueadaException.class, () -> veiculoService.salvar("b-304", new VeiculoRequest("GHT-5031", "Fiat Argo", "branco"), helena));
    }

    @Test
    void atualizarTest() {
        var helena = logado("Helena Prado");
        buscar(bloqueioRepository, bloqueio -> "GHT-5031".equals(bloqueio.getPlaca())).setPlaca("QNX-3C58");
        bloqueioRepository.flush();

        var unidade = veiculoService.atualizar("b-304", id("QNX3C58"), new VeiculoRequest("QNX3C58", "Honda HR-V", "preto"), helena);

        Assertions.assertEquals("preto", unidade.veiculos().getFirst().cor());
        conferirAcao("Editou o veículo", "QNX3C58");
        Assertions.assertThrows(PlacaRepetidaException.class, () -> veiculoService.atualizar("b-304", id("QNX3C58"), new VeiculoRequest("RTB5C20", "Honda HR-V", "preto"), helena));
        Assertions.assertThrows(VeiculoNaoEncontradoException.class, () -> veiculoService.atualizar("b-304", id("RTB5C20"), new VeiculoRequest("RTB5C20", "Fiat Argo", "preto"), helena));
    }

    @Test
    void deletarTest() {
        veiculoService.deletar("b-304", id("QNX3C58"), logado("Helena Prado"));

        Assertions.assertTrue(unidadeService.detalhar(unidadeService.buscar("b-304")).veiculos().isEmpty());
        conferirAcao("Removeu o veículo", "QNX3C58");
    }

    private UUID id(String placa) {
        return buscar(veiculoRepository, veiculo -> veiculo.getPlaca().equals(placa)).getId();
    }

    private void conferirAcao(String descricao, String alvo) {
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertEquals(alvo, acao.getAlvo());
        Assertions.assertEquals(descricao, acao.getDescricao());
        Assertions.assertEquals("304", acao.getUnidade().getApartamento());
        acaoRepository.deleteAll();
    }
}