package br.com.arautoapi.service.sessao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.UsuarioSemAcessoException;
import br.com.arautoapi.model.dto.sessao.SessaoAbertaDTO;
import br.com.arautoapi.model.dto.sessao.SessaoRequest;
import br.com.arautoapi.model.dto.turno.TurnoRequest;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.sessao.Sessao;
import br.com.arautoapi.repository.sessao.SessaoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.function.Consumer;

@SpringBootTest
class SessaoServiceTest extends AbstractTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private SessaoService sessaoService;

    @Autowired
    private SessaoRepository sessaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void salvarTest() {
        var token = abrir("Marcos Ribeiro", sessao -> {});

        Assertions.assertTrue(sessaoRepository.findAll().stream().noneMatch(sessao -> sessao.getToken().equals(token)));
    }

    @Test
    void salvarSemAcessoTest() {
        var otto = buscar(usuarioRepository, usuario -> usuario.getNome().equals("Otto Lins")).getId();

        Assertions.assertThrows(UsuarioSemAcessoException.class, () -> sessaoService.salvar(new SessaoRequest(otto)));
        Assertions.assertThrows(UsuarioSemAcessoException.class, () -> sessaoService.salvar(new SessaoRequest(UUID.randomUUID())));
    }

    @Test
    void buscarTest() {
        var token = abrir("Marcos Ribeiro", sessao -> {});

        Assertions.assertTrue(sessaoService.buscar(token, true).isPresent());
        Assertions.assertTrue(sessaoService.buscar("outro", true).isEmpty());
    }

    @Test
    void buscarPorteiroDepoisDeDozeHorasTest() {
        var dentro = abrir("Marcos Ribeiro", sessao -> sessao.setDataCriacao(OffsetDateTime.now().minusHours(12).plusMinutes(1)));
        var fora = abrir("Marcos Ribeiro", sessao -> sessao.setDataCriacao(OffsetDateTime.now().minusHours(12)));

        Assertions.assertTrue(sessaoService.buscar(dentro, true).isPresent());
        Assertions.assertTrue(sessaoService.buscar(fora, true).isEmpty());
    }

    @Test
    void buscarSindicoParadoTest() {
        var dentro = abrir("Helena Prado", sessao -> sessao.setUltimoUso(OffsetDateTime.now().minusMinutes(29)));
        var fora = abrir("Helena Prado", sessao -> sessao.setUltimoUso(OffsetDateTime.now().minusMinutes(30)));

        Assertions.assertTrue(sessaoService.buscar(dentro, true).isPresent());
        Assertions.assertTrue(sessaoService.buscar(fora, true).isEmpty());
    }

    @Test
    void buscarSemContarComoUsoTest() {
        var parada = OffsetDateTime.now().minusMinutes(20);
        var token = abrir("Helena Prado", sessao -> sessao.setUltimoUso(parada));

        sessaoService.buscar(token, false);
        Assertions.assertTrue(ultimoUso().isBefore(parada.plusMinutes(1)));

        sessaoService.buscar(token, true);
        Assertions.assertTrue(ultimoUso().isAfter(parada.plusMinutes(1)));
    }

    @Test
    void buscarUsuarioDesativadoTest() {
        var token = abrir("Marcos Ribeiro", sessao -> {
            sessao.getUsuario().setAtivo(false);
            sessao.getUsuario().setDesativacao(new Autoria(null, OffsetDateTime.now()));
        });

        Assertions.assertTrue(sessaoService.buscar(token, true).isEmpty());
    }

    @Test
    void deletarTest() {
        var token = abrir("Marcos Ribeiro", sessao -> {});

        sessaoService.deletar(token);
        Assertions.assertTrue(sessaoService.buscar(token, true).isEmpty());
    }

    @Test
    void deletarExpiradasTest() {
        sessaoRepository.deleteAll();
        abrir("Marcos Ribeiro", sessao -> sessao.setUltimoUso(OffsetDateTime.now().minusHours(2)));
        abrir("Marcos Ribeiro", sessao -> sessao.setDataCriacao(OffsetDateTime.now().minusHours(13)));
        abrir("Helena Prado", sessao -> sessao.setDataCriacao(OffsetDateTime.now().minusHours(13)));
        abrir("Helena Prado", sessao -> sessao.setUltimoUso(OffsetDateTime.now().minusHours(2)));

        sessaoService.deletarExpiradas();
        Assertions.assertEquals(2, sessaoRepository.count());
    }

    private String abrir(String nome, Consumer<Sessao> ajustar) {
        var usuario = buscar(usuarioRepository, candidato -> candidato.getNome().equals(nome));
        var existentes = sessaoRepository.findAll();
        var token = sessaoService.salvar(new SessaoRequest(usuario.getId())).token();

        ajustar.accept(buscar(sessaoRepository, sessao -> !existentes.contains(sessao)));
        entityManager.flush();
        return token;
    }

    private OffsetDateTime ultimoUso() {
        entityManager.clear();
        return buscar(sessaoRepository, sessao -> sessao.getUsuario().getNome().equals("Helena Prado")).getUltimoUso();
    }

    @Test
    void passarTurnoTest() {
        var token = abrir("Marcos Ribeiro", sessao -> {});
        var nova = sessaoService.passarTurno(new TurnoRequest(logado("Joana Melo").id()), new SessaoAbertaDTO(token, logado("Marcos Ribeiro")));

        Assertions.assertEquals("Joana Melo", nova.usuario().nome());
        Assertions.assertTrue(sessaoService.buscar(token, true).isEmpty());
        Assertions.assertEquals("Joana Melo", sessaoService.buscar(nova.token(), true).orElseThrow().nome());
    }
}