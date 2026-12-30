package br.com.arautoapi.service.autorizacao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.enums.TipoValidade;
import br.com.arautoapi.exceptions.AutorizacaoNaoEncontradaException;
import br.com.arautoapi.exceptions.AutorizacaoVencidaException;
import br.com.arautoapi.exceptions.PlacaBloqueadaException;
import br.com.arautoapi.exceptions.UnidadeNaoEncontradaException;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.autorizacao.ValidadeRequest;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.autorizacao.AutorizacaoRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.util.DataUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class AutorizacaoServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private EntradaRepository entradaRepository;

    @Autowired
    private AutorizacaoService autorizacaoService;

    @Autowired
    private AutorizacaoRepository autorizacaoRepository;

    @BeforeEach
    void setUp() {
        acaoRepository.deleteAll();
        entradaRepository.deleteAll();
        autorizacaoRepository.deleteAll();
    }

    @Test
    void listarTest() {
        var hoje = DataUtil.hoje();
        var marcos = logado("Marcos Ribeiro");
        autorizacaoService.salvar(autorizacao("De ontem", null, noDia(hoje.minusDays(1))), marcos);
        autorizacaoService.salvar(autorizacao("Período acabado", null, new ValidadeRequest(TipoValidade.PERIODO, null, hoje.minusDays(5), hoje.minusDays(1), null)), marcos);
        autorizacaoService.salvar(autorizacao("Período até hoje", null, new ValidadeRequest(TipoValidade.PERIODO, null, hoje.minusDays(5), hoje, null)), marcos);
        autorizacaoService.salvar(autorizacao("De amanhã", null, noDia(hoje.plusDays(1))), marcos);

        Assertions.assertEquals(List.of("De amanhã", "Período até hoje"), nomes(autorizacaoService.listar()));
    }

    @Test
    void listarEsperadosTest() {
        var hoje = DataUtil.hoje();
        var marcos = logado("Marcos Ribeiro");
        autorizacaoService.salvar(autorizacao("De amanhã", null, noDia(hoje.plusDays(1))), marcos);
        autorizacaoService.salvar(autorizacao("Carlos Souza", null, noDia(hoje)), marcos);
        Assertions.assertEquals(List.of("Carlos Souza"), nomes(autorizacaoService.listarEsperados()));

        var entrada = registrarEntrada("Carlos Souza");
        Assertions.assertTrue(autorizacaoService.listarEsperados().isEmpty());
        Assertions.assertEquals(DataUtil.noHorarioDoCondominio(entrada.getDataCriacao()), autorizacaoService.listar().getFirst().entrouEm());

        entrada.setSituacao(SituacaoDaEntrada.ANULADA);
        entrada.setAnulacao(new Autoria(entrada.getPorteiro(), OffsetDateTime.now()));
        entradaRepository.flush();
        Assertions.assertEquals(List.of("Carlos Souza"), nomes(autorizacaoService.listarEsperados()));
    }

    @Test
    void salvarTest() {
        var autorizacao = autorizacaoService.salvar(autorizacao("Edson Falcão", "ABC1D23", noDia(DataUtil.hoje())), logado("Marcos Ribeiro"));

        Assertions.assertNull(autorizacao.entrouEm());
        Assertions.assertNull(autorizacao.alteracao());
        Assertions.assertNotNull(autorizacao.registradaEm());
        Assertions.assertEquals("304", autorizacao.unidade().apartamento());
        Assertions.assertEquals("Marcos Ribeiro", autorizacao.registradaPor());
        conferirAcao("Autorizou", "Edson Falcão");
    }

    @Test
    void salvarRecusadoTest() {
        var marcos = logado("Marcos Ribeiro");
        var semUnidade = new AutorizacaoRequest("Carlos Souza", null, new EnderecoUnidadeRequest("Z", "1", null), "Renata Dias", noDia(DataUtil.hoje()));

        Assertions.assertThrows(UnidadeNaoEncontradaException.class, () -> autorizacaoService.salvar(semUnidade, marcos));
        Assertions.assertThrows(PlacaBloqueadaException.class, () -> autorizacaoService.salvar(autorizacao("Carlos Souza", "ght 5031", noDia(DataUtil.hoje())), marcos));
    }

    @Test
    void atualizarTest() {
        var id = autorizacaoService.salvar(autorizacao("Carlos Souza", "ABC1D23", noDia(DataUtil.hoje())), logado("Marcos Ribeiro")).id();
        acaoRepository.deleteAll();

        var editada = autorizacaoService.atualizar(id, autorizacao("Carla Souza", null, new ValidadeRequest(TipoValidade.DIAS_DA_SEMANA, null, null, null, List.of(1, 3))), logado("Joana Melo"));
        autorizacaoRepository.flush();

        Assertions.assertNull(editada.placa());
        Assertions.assertNull(editada.validade().dia());
        Assertions.assertEquals("Carla Souza", editada.nome());
        Assertions.assertEquals("Joana Melo", editada.alteracao().por());
        Assertions.assertEquals("Marcos Ribeiro", editada.registradaPor());
        Assertions.assertEquals(List.of(1, 3), editada.validade().dias());
        conferirAcao("Editou a autorização de", "Carlos Souza");
    }

    @Test
    void atualizarRecusadoTest() {
        var marcos = logado("Marcos Ribeiro");
        var id = autorizacaoService.salvar(autorizacao("Carlos Souza", null, noDia(DataUtil.hoje())), marcos).id();

        Assertions.assertThrows(PlacaBloqueadaException.class, () -> autorizacaoService.atualizar(id, autorizacao("Carlos Souza", "GHT5031", noDia(DataUtil.hoje())), marcos));
        Assertions.assertThrows(AutorizacaoNaoEncontradaException.class, () -> autorizacaoService.atualizar(UUID.randomUUID(), autorizacao("Carlos Souza", null, noDia(DataUtil.hoje())), marcos));
    }

    @Test
    void deletarTest() {
        var marcos = logado("Marcos Ribeiro");
        var id = autorizacaoService.salvar(autorizacao("Carlos Souza", null, noDia(DataUtil.hoje())), marcos).id();
        acaoRepository.deleteAll();

        autorizacaoService.deletar(id, marcos);

        Assertions.assertTrue(autorizacaoRepository.existsById(id));
        Assertions.assertTrue(autorizacaoService.listar().isEmpty());
        conferirAcao("Cancelou a autorização de", "Carlos Souza");
        Assertions.assertThrows(AutorizacaoNaoEncontradaException.class, () -> autorizacaoService.deletar(id, marcos));
    }

    private Entrada registrarEntrada(String nome) {
        var autorizacao = buscar(autorizacaoRepository, candidata -> candidata.getNome().equals(nome));
        var entrada = new Entrada();

        entrada.setNome(nome);
        entrada.setAutorizacao(autorizacao);
        entrada.setTipo(TipoPessoa.VISITANTE);
        entrada.setUnidade(autorizacao.getUnidade());
        entrada.setSituacao(SituacaoDaEntrada.REGISTRADA);
        entrada.setPorteiro(autorizacao.getRegistradaPor());
        entrada.setValidadeUsada(autorizacao.getValidade());

        return entradaRepository.saveAndFlush(entrada);
    }

    private List<String> nomes(List<AutorizacaoResponse> autorizacoes) {
        return autorizacoes.stream().map(AutorizacaoResponse::nome).toList();
    }

    private AutorizacaoRequest autorizacao(String nome, String placa, ValidadeRequest validade) {
        return new AutorizacaoRequest(nome, placa, new EnderecoUnidadeRequest("B", "304", null), "Renata Dias", validade);
    }

    private ValidadeRequest noDia(LocalDate dia) {
        return new ValidadeRequest(TipoValidade.UM_DIA, dia, null, null, null);
    }

    private void conferirAcao(String descricao, String alvo) {
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertEquals(alvo, acao.getAlvo());
        Assertions.assertEquals(descricao, acao.getDescricao());
        Assertions.assertEquals("304", acao.getUnidade().getApartamento());
        Assertions.assertEquals(List.of(alvo, "Renata Dias"), acao.getPessoas());
    }

    @Test
    void listarDeHojeTest() {
        var marcos = logado("Marcos Ribeiro");
        autorizacaoService.salvar(autorizacao("De amanhã", null, noDia(DataUtil.hoje().plusDays(1))), marcos);
        autorizacaoService.salvar(autorizacao("Carlos Souza", null, noDia(DataUtil.hoje())), marcos);
        registrarEntrada("Carlos Souza");

        Assertions.assertEquals(List.of("Carlos Souza"), nomes(autorizacaoService.listarDeHoje()));
    }

    @Test
    void buscarQueValeHojeTest() {
        var marcos = logado("Marcos Ribeiro");
        var deHoje = autorizacaoService.salvar(autorizacao("Carlos Souza", null, noDia(DataUtil.hoje())), marcos).id();
        var deAmanha = autorizacaoService.salvar(autorizacao("Carlos Souza", null, noDia(DataUtil.hoje().plusDays(1))), marcos).id();
        var unidade = buscar(autorizacaoRepository, autorizacao -> autorizacao.getId().equals(deHoje)).getUnidade();
        var outraUnidade = new Unidade();
        outraUnidade.setId(UUID.randomUUID());

        Assertions.assertEquals(deHoje, autorizacaoService.buscarQueValeHoje(deHoje, unidade).getId());
        Assertions.assertThrows(AutorizacaoVencidaException.class, () -> autorizacaoService.buscarQueValeHoje(deAmanha, unidade));
        Assertions.assertThrows(AutorizacaoVencidaException.class, () -> autorizacaoService.buscarQueValeHoje(deHoje, outraUnidade));

        autorizacaoService.deletar(deHoje, marcos);
        Assertions.assertThrows(AutorizacaoVencidaException.class, () -> autorizacaoService.buscarQueValeHoje(deHoje, unidade));
    }
}