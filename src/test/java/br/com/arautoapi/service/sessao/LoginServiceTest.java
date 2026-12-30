package br.com.arautoapi.service.sessao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.CredenciaisInvalidasException;
import br.com.arautoapi.exceptions.SenhaJaTrocadaException;
import br.com.arautoapi.exceptions.SenhaRepetidaException;
import br.com.arautoapi.model.dto.sessao.LoginRequestDTO;
import br.com.arautoapi.model.dto.sessao.NovaSenhaRequestDTO;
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
        var sessao = Assertions.assertDoesNotThrow(() -> loginService.entrar(new LoginRequestDTO("marcos.ribeiro", "guarita123")));
        Assertions.assertNotNull(sessao.token());
    }

    @Test
    void entrarComSenhaProvisoriaTest() {
        var sessao = Assertions.assertDoesNotThrow(() -> loginService.entrar(new LoginRequestDTO("bruno.teles", "portao-4821")));
        Assertions.assertNull(sessao.token());
    }

    @Test
    void entrarComMesmoErroTest() {
        var recusados = List.of(
                new LoginRequestDTO("marcos.ribeiro", "outra"),
                new LoginRequestDTO("ninguem", "guarita123"),
                new LoginRequestDTO("otto.lins", "guarita123"));

        for (var recusado : recusados) {
            var erro = Assertions.assertThrows(CredenciaisInvalidasException.class, () -> loginService.entrar(recusado));
            Assertions.assertEquals("Usuário ou senha incorretos!", erro.getMessage());
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void entrarComErroGravadoTest() {
        try {
            Assertions.assertThrows(CredenciaisInvalidasException.class, () -> loginService.entrar(new LoginRequestDTO("fora.da.transacao", "outra")));
            Assertions.assertTrue(tentativaLoginRepository.existsById("fora.da.transacao"));
        } finally {
            tentativaLoginRepository.deleteById("fora.da.transacao");
        }
    }

    @Test
    void trocarSenhaProvisoriaTest() {
        var novaSenhaRequestDTO = new NovaSenhaRequestDTO(
                "bruno.teles",
                "portao-4821",
                "jardim florido");

        var sessao = Assertions.assertDoesNotThrow(() -> loginService.trocarSenhaProvisoria(novaSenhaRequestDTO));
        Assertions.assertNotNull(sessao.token());
        Assertions.assertNotNull(loginService.entrar(new LoginRequestDTO("bruno.teles", "jardim florido")).token());
        Assertions.assertNotNull(buscar(acaoRepository, acao -> acao.getUsuario().getUsuario().equals("bruno.teles")));
    }

    @Test
    void trocarSenhaProvisoriaRecusadaTest() {
        var repetida = new NovaSenhaRequestDTO(
                "bruno.teles",
                "portao-4821",
                "portao-4821");
        var jaTrocada = new NovaSenhaRequestDTO(
                "marcos.ribeiro",
                "guarita123",
                "jardim florido");

        Assertions.assertThrows(SenhaRepetidaException.class, () -> loginService.trocarSenhaProvisoria(repetida));
        Assertions.assertThrows(SenhaJaTrocadaException.class, () -> loginService.trocarSenhaProvisoria(jaTrocada));
    }
}