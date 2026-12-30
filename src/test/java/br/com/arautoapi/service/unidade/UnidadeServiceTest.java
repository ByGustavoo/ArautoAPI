package br.com.arautoapi.service.unidade;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.exceptions.RamalRepetidoException;
import br.com.arautoapi.exceptions.UnidadeComHistoricoException;
import br.com.arautoapi.exceptions.UnidadeNaoEncontradaException;
import br.com.arautoapi.exceptions.UnidadeRepetidaException;
import br.com.arautoapi.model.dto.unidade.AtualizarUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.MoradorResponse;
import br.com.arautoapi.model.dto.unidade.TitularRequest;
import br.com.arautoapi.model.dto.unidade.UnidadeRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.repository.acao.AcaoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class UnidadeServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private UnidadeService unidadeService;

    @BeforeEach
    void setUp() {
        acaoRepository.deleteAll();
    }

    @Test
    void listarTest() {
        unidadeService.salvar(apartamento("10", "101", "91"), logado("Helena Prado"));
        unidadeService.salvar(apartamento("2", "1001", "92"), logado("Helena Prado"));
        unidadeService.salvar(apartamento("2", "201", "93"), logado("Helena Prado"));

        var unidades = unidadeService.listar();
        var enderecos = unidades.stream().map(unidade -> unidade.unidade().bloco() + "-" + unidade.unidade().apartamento()).toList();
        var renata = unidades.stream().filter(unidade -> unidade.ramal().equals("2304")).findFirst().orElseThrow();

        Assertions.assertEquals(List.of("2-201", "2-1001", "10-101", "A-101"), enderecos.subList(0, 4));
        Assertions.assertEquals("12", unidades.getLast().unidade().casa());
        Assertions.assertEquals(1, renata.encomendasPendentes());
        Assertions.assertEquals(List.of("47", "48"), renata.vagas());
        Assertions.assertEquals(List.of("Renata Dias", "Pedro Dias", "Alice Dias"), renata.moradores().stream().map(MoradorResponse::nome).toList());
    }

    @Test
    void buscarTest() {
        Assertions.assertEquals("4008", unidadeService.buscar("casa-08").getRamal());
        Assertions.assertThrows(UnidadeNaoEncontradaException.class, () -> unidadeService.buscar("z-1"));
    }

    @Test
    void detalharTest() {
        var unidade = unidadeService.detalhar(unidadeService.buscar("casa-08"));

        Assertions.assertNull(unidade.unidade().bloco());
        Assertions.assertEquals(2, unidade.veiculos().size());
        Assertions.assertTrue(unidade.moradores().getFirst().titular());
    }

    @Test
    void salvarTest() {
        var unidade = unidadeService.salvar(apartamento("D", "305", "5305"), logado("Helena Prado"));

        Assertions.assertTrue(unidade.moradores().getFirst().titular());
        Assertions.assertEquals("Paulo Nunes", unidade.moradores().getFirst().nome());
        Assertions.assertEquals("d-305", unidadeService.buscar("d-305").getChave());
        conferirAcao("Cadastrou a unidade", "305");
    }

    @Test
    void salvarRecusadoTest() {
        var helena = logado("Helena Prado");

        Assertions.assertThrows(UnidadeRepetidaException.class, () -> unidadeService.salvar(apartamento("B", "304", "5305"), helena));
        Assertions.assertThrows(RamalRepetidoException.class, () -> unidadeService.salvar(apartamento("D", "305", "2304"), helena));
        Assertions.assertThrows(PermissaoNegadaException.class, () -> unidadeService.salvar(apartamento("D", "305", "5305"), logado("Marcos Ribeiro")));
    }

    @Test
    void atualizarTest() {
        var unidade = unidadeService.atualizar("b-304", new AtualizarUnidadeRequest("2304", List.of("50")), logado("Helena Prado"));

        Assertions.assertEquals(List.of("50"), unidade.vagas());
        conferirAcao("Editou a unidade", "304");
        Assertions.assertThrows(RamalRepetidoException.class, () -> unidadeService.atualizar("b-304", new AtualizarUnidadeRequest("4008", List.of()), logado("Helena Prado")));
    }

    @Test
    void deletarTest() {
        var helena = logado("Helena Prado");
        unidadeService.salvar(new UnidadeRequest(new EnderecoUnidadeRequest("D", "305", null), "5305", List.of(), null), helena);
        acaoRepository.deleteAll();

        unidadeService.deletar("d-305", helena);

        conferirAcao("Excluiu a unidade", "305");
        Assertions.assertThrows(UnidadeNaoEncontradaException.class, () -> unidadeService.deletar("d-305", helena));
        Assertions.assertThrows(UnidadeComHistoricoException.class, () -> unidadeService.deletar("b-304", helena));
    }

    @Test
    void travarParaMudarTest() {
        Assertions.assertEquals("Helena Prado", unidadeService.travarParaMudar(logado("Helena Prado")).getNome());
    }

    private UnidadeRequest apartamento(String bloco, String numero, String ramal) {
        return new UnidadeRequest(new EnderecoUnidadeRequest(bloco, numero, null), ramal, List.of("14"), new TitularRequest("Paulo Nunes", null));
    }

    private void conferirAcao(String descricao, String apartamento) {
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertNull(acao.getAlvo());
        Assertions.assertEquals(descricao, acao.getDescricao());
        Assertions.assertEquals(apartamento, acao.getUnidade().getApartamento());
    }

    @Test
    void buscarPeloEnderecoTest() {
        Assertions.assertEquals("b-304", unidadeService.buscar(new EnderecoUnidadeRequest("B", "304", null)).getChave());
        Assertions.assertThrows(UnidadeNaoEncontradaException.class, () -> unidadeService.buscar(new EnderecoUnidadeRequest(null, null, "99")));
    }

    @Test
    void detalharTodasTest() {
        var unidades = unidadeService.detalharTodas();

        Assertions.assertEquals(unidadeService.listar().size(), unidades.size());
        Assertions.assertEquals(unidadeService.detalhar(unidadeService.buscar("b-304")), unidades.get(unidadeService.buscar("b-304")));
    }
}