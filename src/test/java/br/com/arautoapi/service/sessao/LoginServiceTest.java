package br.com.arautoapi.service.sessao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.CredenciaisInvalidasException;
import br.com.arautoapi.exceptions.SenhaJaTrocadaException;
import br.com.arautoapi.exceptions.SenhaRepetidaException;
import br.com.arautoapi.model.dto.sessao.LoginRequest;
import br.com.arautoapi.model.dto.sessao.NovaSenhaRequest;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.sessao.TentativaLoginRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SpringBootTest
class LoginServiceTest extends AbstractTest {

    @Autowired
    private LoginService loginService;

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private TentativaLoginRepository tentativaLoginRepository;

    @Test
    void entrarTest() {
        var sessao = Assertions.assertDoesNotThrow(() -> loginService.entrar(new LoginRequest("marcos.ribeiro", "guarita123")));
        Assertions.assertNotNull(sessao.token());
    }

    @Test
    void entrarComSenhaProvisoriaTest() {
        var sessao = Assertions.assertDoesNotThrow(() -> loginService.entrar(new LoginRequest("bruno.teles", "portao-4821")));
        Assertions.assertNull(sessao.token());
    }

    @Test
    void entrarComMesmoErroTest() {
        var recusados = List.of(
                new LoginRequest("marcos.ribeiro", "outra"),
                new LoginRequest("ninguem", "guarita123"),
                new LoginRequest("otto.lins", "guarita123"));

        for (var recusado : recusados) {
            var erro = Assertions.assertThrows(CredenciaisInvalidasException.class, () -> loginService.entrar(recusado));
            Assertions.assertEquals("Usuário ou senha incorretos!", erro.getMessage());
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void entrarComErroGravadoTest() {
        try {
            Assertions.assertThrows(CredenciaisInvalidasException.class, () -> loginService.entrar(new LoginRequest("fora.da.transacao", "outra")));
            Assertions.assertTrue(tentativaLoginRepository.existsById("fora.da.transacao"));
        } finally {
            tentativaLoginRepository.deleteById("fora.da.transacao");
        }
    }

    @Test
    void trocarSenhaProvisoriaTest() {
        var novaSenhaRequest = new NovaSenhaRequest(
                "bruno.teles",
                "portao-4821",
                "jardim florido");

        var sessao = Assertions.assertDoesNotThrow(() -> loginService.trocarSenhaProvisoria(novaSenhaRequest));
        Assertions.assertNotNull(sessao.token());
        Assertions.assertNotNull(loginService.entrar(new LoginRequest("bruno.teles", "jardim florido")).token());
        Assertions.assertNotNull(buscar(acaoRepository, acao -> acao.getUsuario().getUsuario().equals("bruno.teles")));
    }

    @Test
    void trocarSenhaProvisoriaRecusadaTest() {
        var repetida = new NovaSenhaRequest(
                "bruno.teles",
                "portao-4821",
                "portao-4821");
        var jaTrocada = new NovaSenhaRequest(
                "marcos.ribeiro",
                "guarita123",
                "jardim florido");

        Assertions.assertThrows(SenhaRepetidaException.class, () -> loginService.trocarSenhaProvisoria(repetida));
        Assertions.assertThrows(SenhaJaTrocadaException.class, () -> loginService.trocarSenhaProvisoria(jaTrocada));
    }
}