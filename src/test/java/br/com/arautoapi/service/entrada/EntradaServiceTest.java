package br.com.arautoapi.service.entrada;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.enums.TipoValidade;
import br.com.arautoapi.exceptions.AutorizacaoVencidaException;
import br.com.arautoapi.exceptions.EntradaBloqueadaException;
import br.com.arautoapi.exceptions.EntradaNaoEncontradaException;
import br.com.arautoapi.exceptions.EntradaNaoRegistradaException;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.exceptions.PrazoDeAnulacaoEncerradoException;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.ValidadeRequest;
import br.com.arautoapi.model.dto.entrada.EntradaNegadaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaResponse;
import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.util.DataUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class EntradaServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private EntradaRepository entradaRepository;

    @Autowired
    private AutorizacaoService autorizacaoService;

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

    @Test
    void buscarDoDiaTest() {
        entradaRepository.deleteAll();
        entradaService.salvar(entrada("Carlos Souza", null, null), logado("Marcos Ribeiro"));
        entradaService.salvarNegada(negada("Edson Falcão"), logado("Marcos Ribeiro"));

        var dia = entradaService.buscarDoDia(DataUtil.hoje());

        Assertions.assertEquals(DataUtil.hoje().minusDays(29), dia.primeiroDia());
        Assertions.assertEquals(List.of("Edson Falcão", "Carlos Souza"), dia.entradas().stream().map(RegistroDeEntradaResponse::nome).toList());
        Assertions.assertTrue(entradaService.buscarDoDia(DataUtil.hoje().minusDays(1)).entradas().isEmpty());
        Assertions.assertEquals(List.of("Carlos Souza"), entradaService.listarDeHoje().stream().map(EntradaResponse::nome).toList());
    }

    @Test
    void listarDeHojeTest() {
        entradaRepository.deleteAll();

        Assertions.assertTrue(entradaService.listarDeHoje().isEmpty());
    }

    @Test
    void salvarTest() {
        acaoRepository.deleteAll();
        var visita = entradaService.salvar(entrada("Carlos Souza", "ABC1D23", null), logado("Marcos Ribeiro"));
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertFalse(visita.negada());
        Assertions.assertNotNull(visita.dataHora());
        Assertions.assertEquals("Renata Dias", visita.morador());
        Assertions.assertEquals("Marcos Ribeiro", visita.porteiro());
        Assertions.assertEquals("Carlos Souza", acao.getAlvo());
        Assertions.assertEquals(List.of("ABC1D23"), acao.getPlacas());
        Assertions.assertEquals("Registrou a entrada de", acao.getDescricao());
    }

    @Test
    void salvarComAutorizacaoTest() {
        var marcos = logado("Marcos Ribeiro");
        var id = autorizar("Carlos Souza");
        var visita = entradaService.salvar(entrada("Carlos Souza", null, id), marcos);
        autorizacaoService.atualizar(id, new AutorizacaoRequest("Carlos Souza", null, new EnderecoUnidadeRequest("B", "304", null), "Renata Dias", new ValidadeRequest(TipoValidade.DIAS_DA_SEMANA, null, null, null, List.of(0, 1, 2, 3, 4, 5, 6))), marcos);
        entradaRepository.flush();

        var registro = entradaService.buscarDoDia(DataUtil.hoje()).entradas().stream().filter(entrada -> entrada.id().equals(visita.id())).findFirst().orElseThrow();

        Assertions.assertEquals(id, registro.autorizacao().id());
        Assertions.assertEquals(TipoValidade.UM_DIA, registro.autorizacao().validade().tipo());
        Assertions.assertThrows(AutorizacaoVencidaException.class, () -> entradaService.salvar(entrada("Carlos Souza", null, UUID.randomUUID()), marcos));
    }

    @Test
    void salvarBloqueadoTest() {
        var erro = Assertions.assertThrows(EntradaBloqueadaException.class, () -> entradaService.salvar(entrada("Carlos Souza", "ght5031", null), logado("Helena Prado")));

        Assertions.assertEquals("Edson Falcão", erro.getBloqueio().nome());
        Assertions.assertDoesNotThrow(() -> entradaService.salvar(entrada("Edson Falcão", null, null), logado("Marcos Ribeiro")));
    }

    @Test
    void salvarNegadaTest() {
        var visita = entradaService.salvarNegada(negada("Edson Falcão"), logado("Marcos Ribeiro"));

        Assertions.assertTrue(visita.negada());
        Assertions.assertNull(visita.unidade());
        Assertions.assertNull(visita.morador());
    }

    @Test
    void anularTest() {
        var marcos = logado("Marcos Ribeiro");
        var id = entradaService.salvar(entrada("Carlos Souza", null, null), marcos).id();

        Assertions.assertThrows(PermissaoNegadaException.class, () -> entradaService.anular(id, logado("Joana Melo")));
        var registro = entradaService.anular(id, marcos);

        Assertions.assertEquals(SituacaoDaEntrada.ANULADA, registro.situacao());
        Assertions.assertEquals("Marcos Ribeiro", registro.anulacao().por());
        Assertions.assertThrows(EntradaNaoRegistradaException.class, () -> entradaService.anular(id, marcos));
        Assertions.assertThrows(EntradaNaoEncontradaException.class, () -> entradaService.anular(UUID.randomUUID(), marcos));
    }

    @Test
    void anularDepoisDoPrazoTest() {
        var marcos = logado("Marcos Ribeiro");
        var id = entradaService.salvar(entrada("Carlos Souza", null, null), marcos).id();
        entradaRepository.findById(id).orElseThrow().setDataCriacao(OffsetDateTime.now().minusMinutes(10));

        Assertions.assertThrows(PrazoDeAnulacaoEncerradoException.class, () -> entradaService.anular(id, marcos));
        Assertions.assertDoesNotThrow(() -> entradaService.anular(id, logado("Helena Prado")));
    }

    private EntradaNegadaRequest negada(String nome) {
        return new EntradaNegadaRequest(nome, TipoPessoa.VISITANTE, null, "GHT-5031", null, null, "insistiu em entrar");
    }

    private UUID autorizar(String nome) {
        var validade = new ValidadeRequest(TipoValidade.UM_DIA, DataUtil.hoje(), null, null, null);
        var autorizacaoRequest = new AutorizacaoRequest(nome, null, new EnderecoUnidadeRequest("B", "304", null), "Renata Dias", validade);

        return autorizacaoService.salvar(autorizacaoRequest, logado("Marcos Ribeiro")).id();
    }

    private EntradaRequest entrada(String nome, String placa, UUID idAutorizacao) {
        return new EntradaRequest(nome, TipoPessoa.VISITANTE, null, placa, "12.345.678-9", new EnderecoUnidadeRequest("B", "304", null), "Renata Dias", idAutorizacao);
    }
}