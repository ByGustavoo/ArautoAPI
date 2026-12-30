package br.com.arautoapi.service.usuario;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.exceptions.NomeRepetidoException;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.exceptions.ProprioUsuarioException;
import br.com.arautoapi.exceptions.UsuarioDesativadoException;
import br.com.arautoapi.exceptions.UsuarioJaAtivoException;
import br.com.arautoapi.exceptions.UsuarioNaoEncontradoException;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDoSistemaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.turno.TurnoService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

@SpringBootTest
class UsuarioServiceTest extends AbstractTest {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void setUp() {
        acaoRepository.deleteAll();
    }

    @Test
    void listarQuemPodeEntrarTest() {
        var nomes = usuarioService.listarQuemPodeEntrar().stream().map(QuemPodeEntrarResponse::nome).toList();

        Assertions.assertEquals(List.of("Marcos Ribeiro", "Joana Melo", "Antônio Farias", "Helena Prado", "Bruno Teles"), nomes);
    }

    @Test
    void listarTest() {
        var sistema = usuarioService.listar();
        var nomes = sistema.usuarios().stream().map(UsuarioDoSistemaResponse::nome).toList();

        Assertions.assertEquals("Marcos Ribeiro", sistema.turnoAtual().porteiro());
        Assertions.assertEquals(List.of("Helena Prado", "Marcos Ribeiro", "Joana Melo", "Antônio Farias", "Bruno Teles", "Otto Lins"), nomes);
    }

    @Test
    void salvarTest() {
        var usuario = usuarioService.salvar(porteiro("Lia Campos"), logado("Helena Prado"));

        Assertions.assertNull(usuario.ultimoAcesso());
        Assertions.assertNotNull(usuario.cadastro().em());
        Assertions.assertEquals("Helena Prado", usuario.cadastro().por());
        conferirAcao("Criou o usuário de", "Lia Campos");
    }

    @Test
    void salvarNomeRepetidoTest() {
        for (var nome : List.of("joana melo", "Joana Ramos", "OTTO LINS", "Antonio Farias")) {
            Assertions.assertThrows(NomeRepetidoException.class, () -> usuarioService.salvar(porteiro(nome), logado("Helena Prado")));
        }
    }

    @Test
    void atualizarTest() {
        var usuario = usuarioService.atualizar(id("Marcos Ribeiro"), porteiro("Marcos Reis"), logado("Helena Prado"));

        Assertions.assertEquals("Marcos Reis", usuario.nome());
        Assertions.assertEquals("Porteiro", usuario.cargo());
        Assertions.assertEquals("Marcos Reis", turnoService.buscarAtual().orElseThrow().porteiro());
        conferirAcao("Editou o usuário de", "Marcos Reis");

        Assertions.assertThrows(NomeRepetidoException.class, () -> usuarioService.salvar(porteiro("Marcos Ribeiro"), logado("Helena Prado")));
        Assertions.assertEquals("Marcos Ribeiro", usuarioService.atualizar(id("Marcos Reis"), porteiro("Marcos Ribeiro"), logado("Helena Prado")).nome());
    }

    @Test
    void atualizarPerfilTest() {
        var joana = usuarioService.atualizar(id("Joana Melo"), sindico("Joana Melo"), logado("Helena Prado"));
        Assertions.assertEquals("Síndica", joana.cargo());
        Assertions.assertTrue(turnoService.buscarAtual().isPresent());

        var marcos = usuarioService.atualizar(id("Marcos Ribeiro"), sindico("Marcos Ribeiro"), logado("Helena Prado"));
        Assertions.assertEquals("Síndico", marcos.cargo());
        Assertions.assertTrue(turnoService.buscarAtual().isEmpty());
    }

    @Test
    void atualizarRecusadoTest() {
        var helena = logado("Helena Prado");

        Assertions.assertThrows(UsuarioNaoEncontradoException.class, () -> usuarioService.atualizar(UUID.randomUUID(), porteiro("Lia Campos"), helena));
        Assertions.assertThrows(UsuarioDesativadoException.class, () -> usuarioService.atualizar(id("Otto Lins"), porteiro("Otto Lins"), helena));
        Assertions.assertThrows(NomeRepetidoException.class, () -> usuarioService.atualizar(id("Bruno Teles"), porteiro("Joana Ramos"), helena));
        Assertions.assertThrows(ProprioUsuarioException.class, () -> usuarioService.atualizar(helena.id(), porteiro("Helena Prado"), helena));
    }

    @Test
    void desativarTest() {
        usuarioService.desativar(id("Marcos Ribeiro"), logado("Helena Prado"));

        Assertions.assertTrue(turnoService.buscarAtual().isEmpty());
        Assertions.assertFalse(buscar(usuarioRepository, usuario -> usuario.getNome().equals("Marcos Ribeiro")).isAtivo());
        conferirAcao("Desativou o acesso de", "Marcos Ribeiro");
    }

    @Test
    void desativarRecusadoTest() {
        var helena = logado("Helena Prado");

        Assertions.assertThrows(ProprioUsuarioException.class, () -> usuarioService.desativar(helena.id(), helena));
        Assertions.assertThrows(UsuarioDesativadoException.class, () -> usuarioService.desativar(id("Otto Lins"), helena));
    }

    @Test
    void desativarQuemDesativouTest() {
        var helena = logado("Helena Prado");
        usuarioService.atualizar(id("Joana Melo"), sindico("Joana Melo"), helena);
        var joana = logado("Joana Melo");

        usuarioService.desativar(helena.id(), joana);

        Assertions.assertThrows(PermissaoNegadaException.class, () -> usuarioService.desativar(joana.id(), helena));
    }

    @Test
    void reativarTest() {
        usuarioService.reativar(id("Otto Lins"), logado("Helena Prado"));

        Assertions.assertNull(buscar(usuarioRepository, usuario -> usuario.getNome().equals("Otto Lins")).getDesativacao());
        conferirAcao("Reativou o acesso de", "Otto Lins");
        Assertions.assertThrows(UsuarioJaAtivoException.class, () -> usuarioService.reativar(id("Otto Lins"), logado("Helena Prado")));
    }

    private UsuarioRequest porteiro(String nome) {
        return new UsuarioRequest(nome, PerfilUsuario.PORTEIRO, "18h às 06h");
    }

    private UsuarioRequest sindico(String nome) {
        return new UsuarioRequest(nome, PerfilUsuario.SINDICO, null);
    }

    private UUID id(String nome) {
        return buscar(usuarioRepository, usuario -> usuario.getNome().equals(nome)).getId();
    }

    private void conferirAcao(String descricao, String alvo) {
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertEquals(alvo, acao.getAlvo());
        Assertions.assertEquals(descricao, acao.getDescricao());
        Assertions.assertEquals(List.of(alvo), acao.getPessoas());
        Assertions.assertEquals("Helena Prado", acao.getUsuario().getNome());
    }
}