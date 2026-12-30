package br.com.arautoapi.service.bloqueio;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.enums.TipoValidade;
import br.com.arautoapi.exceptions.BloqueioNaoEncontradoException;
import br.com.arautoapi.exceptions.BloqueioRepetidoException;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.exceptions.PlacaBloqueadaException;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.ValidadeRequest;
import br.com.arautoapi.model.dto.bloqueio.BloqueioRequest;
import br.com.arautoapi.model.dto.bloqueio.DesbloqueioRequest;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.bloqueio.BloqueioRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.util.DataUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class BloqueioServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private BloqueioService bloqueioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntradaRepository entradaRepository;

    @Autowired
    private AutorizacaoService autorizacaoService;

    @Autowired
    private BloqueioRepository bloqueioRepository;

    @BeforeEach
    void setUp() {
        acaoRepository.deleteAll();
        entradaRepository.deleteAll();
    }

    @Test
    void listarTest() {
        var bloqueios = bloqueioService.listar();
        Assertions.assertEquals(List.of("KZP-4410", "Nilton Barreto", "Edson Falcão", "Rogério Tavares"), bloqueios.stream().map(bloqueio -> bloqueio.nome() == null ? bloqueio.placa() : bloqueio.nome()).toList());
        Assertions.assertEquals("Helena Prado, síndica", bloqueios.getFirst().bloqueadoPor());
        Assertions.assertEquals(bloqueios.getFirst().bloqueadoEm().toLocalDate(), bloqueios.getFirst().data());
        Assertions.assertTrue(bloqueios.stream().allMatch(bloqueio -> bloqueio.ultimaTentativa() == null));

        var tentativa = negarEntrada("EDSON FALCAO", null);
        negarEntrada("Outra pessoa", "KZP4410");

        var depois = bloqueioService.listar();
        Assertions.assertNotNull(depois.getFirst().ultimaTentativa());
        Assertions.assertNull(depois.get(1).ultimaTentativa());
        Assertions.assertEquals(DataUtil.noHorarioDoCondominio(tentativa.getDataCriacao()), depois.get(2).ultimaTentativa());
    }

    @Test
    void salvarTest() {
        var marcos = logado("Marcos Ribeiro");
        autorizacaoService.salvar(autorizacao("Carlos Souza", null), marcos);
        autorizacaoService.salvar(autorizacao("Outra pessoa", "ABC-1234"), marcos);
        autorizacaoService.salvar(autorizacao("Paula Reis", "ABC1D23"), marcos);
        var antes = autorizacaoService.listar().size();
        acaoRepository.deleteAll();

        var bloqueio = bloqueioService.salvar(new BloqueioRequest("CARLOS SOUZA", "ABC1234", "ameaça"), logado("Helena Prado"));

        Assertions.assertEquals(DataUtil.hoje(), bloqueio.data());
        Assertions.assertEquals("Helena Prado, síndica", bloqueio.bloqueadoPor());
        Assertions.assertEquals(antes - 2, autorizacaoService.listar().size());
        Assertions.assertEquals(
                List.of("Bloqueou CARLOS SOUZA", "Cancelou a autorização de Carlos Souza", "Cancelou a autorização de Outra pessoa"),
                acaoRepository.findAll().stream().map(acao -> acao.getDescricao() + " " + acao.getAlvo()).sorted().toList());
    }

    @Test
    void salvarRepetidoTest() {
        var helena = logado("Helena Prado");

        recusar(new BloqueioRequest(null, "GHT5031", "vaga"), "A placa já está bloqueada!");
        recusar(new BloqueioRequest("edson falcao", null, "vaga"), "A pessoa já está bloqueada!");
        recusar(new BloqueioRequest("Edson Falcão", "KZP4410", "vaga"), "A pessoa já está bloqueada!");
        Assertions.assertDoesNotThrow(() -> bloqueioService.salvar(new BloqueioRequest("Edson Falcão", "NEW1A23", "vaga"), helena));
        Assertions.assertDoesNotThrow(() -> bloqueioService.salvar(new BloqueioRequest("Nome novo", "KZP4410", "vaga"), helena));
        Assertions.assertThrows(PermissaoNegadaException.class, () -> bloqueioService.salvar(new BloqueioRequest("Ana", null, "vaga"), logado("Marcos Ribeiro")));
    }

    @Test
    void desbloquearTest() {
        var helena = logado("Helena Prado");
        var id = buscar(bloqueioRepository, bloqueio -> "KZP-4410".equals(bloqueio.getPlaca())).getId();

        bloqueioService.desbloquear(id, new DesbloqueioRequest(null), helena);

        var acao = buscar(acaoRepository, Acao.class::isInstance);
        Assertions.assertEquals("KZP-4410", acao.getAlvo());
        Assertions.assertTrue(acao.getPessoas().isEmpty());
        Assertions.assertEquals("Desbloqueou a placa", acao.getDescricao());
        Assertions.assertEquals(3, bloqueioService.listar().size());
        Assertions.assertDoesNotThrow(() -> bloqueioService.validarPlacaLivre("KZP4410"));
        Assertions.assertThrows(BloqueioNaoEncontradoException.class, () -> bloqueioService.desbloquear(id, new DesbloqueioRequest(null), helena));
    }

    @Test
    void travarTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioService.travar());
    }

    @Test
    void validarPlacaLivreTest() {
        Assertions.assertDoesNotThrow(() -> bloqueioService.validarPlacaLivre(null));
        Assertions.assertDoesNotThrow(() -> bloqueioService.validarPlacaLivre("ABC1D23"));
        Assertions.assertThrows(PlacaBloqueadaException.class, () -> bloqueioService.validarPlacaLivre("ght5031"));
    }

    private void recusar(BloqueioRequest bloqueioRequest, String mensagem) {
        var erro = Assertions.assertThrows(BloqueioRepetidoException.class, () -> bloqueioService.salvar(bloqueioRequest, logado("Helena Prado")));

        Assertions.assertEquals(mensagem, erro.getMessage());
    }

    private Entrada negarEntrada(String nome, String placa) {
        var entrada = new Entrada();

        entrada.setNome(nome);
        entrada.setPlaca(placa);
        entrada.setTipo(TipoPessoa.VISITANTE);
        entrada.setSituacao(SituacaoDaEntrada.NEGADA);
        entrada.setPorteiro(buscar(usuarioRepository, usuario -> usuario.getNome().equals("Marcos Ribeiro")));

        return entradaRepository.saveAndFlush(entrada);
    }

    private AutorizacaoRequest autorizacao(String nome, String placa) {
        return new AutorizacaoRequest(
                nome,
                placa,
                new EnderecoUnidadeRequest("B", "304", null),
                "Renata Dias",
                new ValidadeRequest(TipoValidade.UM_DIA, DataUtil.hoje(), null, null, null));
    }

    @Test
    void buscarDaPlacaTest() {
        Assertions.assertTrue(bloqueioService.buscarDaPlaca(null).isEmpty());
        Assertions.assertTrue(bloqueioService.buscarDaPlaca("ABC1D23").isEmpty());
        Assertions.assertEquals("Edson Falcão", bloqueioService.buscarDaPlaca("ght5031").orElseThrow().nome());
    }
}