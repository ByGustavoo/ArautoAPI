package br.com.arautoapi.service.encomenda;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.EncomendaJaRetiradaException;
import br.com.arautoapi.exceptions.EncomendaNaoEncontradaException;
import br.com.arautoapi.model.dto.encomenda.EncomendaRequest;
import br.com.arautoapi.model.dto.encomenda.RetiradaRequest;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import br.com.arautoapi.util.DataUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

@SpringBootTest
class EncomendaServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private EncomendaRepository encomendaRepository;

    @Autowired
    private EncomendaService encomendaService;

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Test
    void listarPendentesTest() {
        var encomendas = encomendaService.listarPendentes(unidade("a-306"));

        Assertions.assertEquals(2, encomendas.size());
        Assertions.assertEquals("1306", encomendas.getFirst().ramal());
        Assertions.assertEquals("Jadlog", encomendas.getFirst().transportadora());
        Assertions.assertTrue(encomendas.getFirst().diasParada() >= 9);
        Assertions.assertTrue(encomendas.getFirst().chegada().isBefore(encomendas.getLast().chegada()));
    }

    @Test
    void listarRetiradasTest() {
        var encomendas = encomendaService.listarRetiradas(unidade("a-405"));

        Assertions.assertEquals(1, encomendas.size());
        Assertions.assertEquals(10, encomendas.getFirst().diasParada());
        Assertions.assertEquals("Patrícia Lessa", encomendas.getFirst().retiradaPor());
        Assertions.assertEquals("Marcos Ribeiro", encomendas.getFirst().entreguePor());
    }

    private Unidade unidade(String chave) {
        return unidadeRepository.findByChave(chave).orElseThrow();
    }

    @Test
    void listarTodasPendentesTest() {
        var encomendas = encomendaService.listarPendentes();

        Assertions.assertEquals(14, encomendas.size());
        Assertions.assertEquals("Fernanda Lopes", encomendas.getFirst().destinatario());
    }

    @Test
    void listarTest() {
        var marcos = logado("Marcos Ribeiro");
        var recente = encomendaService.salvar(encomenda(1, null), marcos).id();
        var antiga = encomendaService.salvar(encomenda(1, null), marcos).id();
        encomendaService.retirar(recente, new RetiradaRequest("Ivo Sampaio"), marcos);
        encomendaService.retirar(antiga, new RetiradaRequest("Ivo Sampaio"), marcos);
        encomendaRepository.findById(antiga).orElseThrow().setRetiradaEm(DataUtil.inicioDoDia(DataUtil.hoje().minusDays(29)).minusSeconds(1));
        encomendaRepository.flush();

        var encomendas = encomendaService.listar();
        var retiradas = encomendas.retiradas().stream().map(RetiradaResponse::id).toList();

        Assertions.assertEquals(recente, retiradas.getFirst());
        Assertions.assertFalse(retiradas.contains(antiga));
        Assertions.assertEquals(encomendaService.listarPendentes(), encomendas.pendentes());
    }

    @Test
    void salvarTest() {
        var encomenda = encomendaService.salvar(encomenda(2, "Caixas"), logado("Marcos Ribeiro"));

        Assertions.assertNotNull(encomenda.chegada());
        Assertions.assertEquals("08", encomenda.unidade().casa());
        Assertions.assertEquals("Marcos Ribeiro", encomenda.recebidaPor());
    }

    @Test
    void salvarAcaoTest() {
        conferirDescricao(1, "caixa", "Registrou 1 caixa para");
        conferirDescricao(2, "Sacolas", "Registrou 2 sacolas para");
        conferirDescricao(1, null, "Registrou 1 pacote para");
        conferirDescricao(2, "frágil", "Registrou 2 pacotes (frágil) para");
    }

    @Test
    void retirarTest() {
        var marcos = logado("Marcos Ribeiro");
        var id = encomendaService.salvar(encomenda(2, "caixa"), marcos).id();
        acaoRepository.deleteAll();

        var retirada = encomendaService.retirar(id, new RetiradaRequest("Ivo Sampaio"), logado("Joana Melo"));
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertEquals(0, retirada.diasParada());
        Assertions.assertEquals("Ivo Sampaio", acao.getAlvo());
        Assertions.assertEquals("Joana Melo", retirada.entreguePor());
        Assertions.assertEquals("Entregou 2 caixas a", acao.getDescricao());
        Assertions.assertEquals(List.of("Ivo Sampaio", "Teresa Sampaio"), acao.getPessoas());
        Assertions.assertThrows(EncomendaJaRetiradaException.class, () -> encomendaService.retirar(id, new RetiradaRequest("Ivo Sampaio"), marcos));
        Assertions.assertThrows(EncomendaNaoEncontradaException.class, () -> encomendaService.retirar(UUID.randomUUID(), new RetiradaRequest("Ivo Sampaio"), marcos));
    }

    private void conferirDescricao(int volumes, String descricao, String esperada) {
        acaoRepository.deleteAll();
        encomendaService.salvar(encomenda(volumes, descricao), logado("Marcos Ribeiro"));

        Assertions.assertEquals(esperada, buscar(acaoRepository, Acao.class::isInstance).getDescricao());
    }

    private EncomendaRequest encomenda(int volumes, String descricao) {
        return new EncomendaRequest(new EnderecoUnidadeRequest(null, null, "08"), "Teresa Sampaio", "Correios", volumes, descricao);
    }
}