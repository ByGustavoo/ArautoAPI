package br.com.arautoapi.service.turno;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.turno.TurnoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class TurnoServiceTest extends AbstractTest {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void setUp() {
        acaoRepository.deleteAll();
    }

    @Test
    void assumirTest() {
        turnoService.assumir(pessoa("Joana Melo"));

        var acao = buscar(acaoRepository, Acao.class::isInstance);
        Assertions.assertEquals("Joana Melo", quemEstaNaPortaria());
        Assertions.assertEquals("Marcos Ribeiro", acao.getAlvo());
        Assertions.assertEquals(List.of("Marcos Ribeiro"), acao.getPessoas());
        Assertions.assertEquals("Joana Melo", acao.getUsuario().getNome());
        Assertions.assertEquals("Assumiu a portaria no lugar de", acao.getDescricao());
        Assertions.assertNotNull(buscar(turnoRepository, turno -> turno.getPorteiro().getNome().equals("Marcos Ribeiro")).getFim());
    }

    @Test
    void assumirSemNinguemTest() {
        turnoRepository.deleteAll();
        turnoRepository.flush();
        turnoService.assumir(pessoa("Joana Melo"));

        var acao = buscar(acaoRepository, Acao.class::isInstance);
        Assertions.assertNull(acao.getAlvo());
        Assertions.assertEquals("Joana Melo", quemEstaNaPortaria());
        Assertions.assertEquals("Assumiu a portaria", acao.getDescricao());
    }

    @Test
    void assumirSemMudarNadaTest() {
        turnoService.assumir(pessoa("Helena Prado"));
        turnoService.assumir(pessoa("Marcos Ribeiro"));

        Assertions.assertEquals(0, acaoRepository.count());
        Assertions.assertEquals(1, turnoRepository.count());
        Assertions.assertEquals("Marcos Ribeiro", quemEstaNaPortaria());
    }

    @Test
    void buscarAtualTest() {
        Assertions.assertEquals("Marcos Ribeiro", turnoService.buscarAtual().orElseThrow().porteiro());
    }

    @Test
    void liberarTest() {
        turnoService.liberar(pessoa("Joana Melo"));
        Assertions.assertEquals("Marcos Ribeiro", quemEstaNaPortaria());

        turnoService.liberar(pessoa("Marcos Ribeiro"));
        Assertions.assertTrue(turnoService.buscarAtual().isEmpty());
    }

    private Usuario pessoa(String nome) {
        return buscar(usuarioRepository, usuario -> usuario.getNome().equals(nome));
    }

    private String quemEstaNaPortaria() {
        return turnoRepository.findByFimIsNull().orElseThrow().getPorteiro().getNome();
    }
}