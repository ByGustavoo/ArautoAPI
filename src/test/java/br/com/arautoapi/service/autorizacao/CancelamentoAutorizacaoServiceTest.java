package br.com.arautoapi.service.autorizacao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.bloqueio.Bloqueio;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.autorizacao.AutorizacaoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CancelamentoAutorizacaoServiceTest extends AbstractTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AutorizacaoRepository autorizacaoRepository;

    @Autowired
    private CancelamentoAutorizacaoService cancelamentoAutorizacaoService;

    @Test
    void cancelarTest() {
        var autorizacao = buscarAutorizacao("Sônia Batista");

        cancelamentoAutorizacaoService.cancelar(autorizacao, buscarHelena());

        Assertions.assertEquals("Helena Prado", autorizacao.getCancelamento().getPor().getNome());
    }

    @Test
    void cancelarAtingidasTest() {
        var bloqueio = new Bloqueio();
        bloqueio.setNome("sonia batista");

        cancelamentoAutorizacaoService.cancelarAtingidas(bloqueio, buscarHelena());

        Assertions.assertNull(buscarAutorizacao("Cleide Rocha").getCancelamento());
        Assertions.assertNotNull(buscarAutorizacao("Sônia Batista").getCancelamento());
    }

    private Usuario buscarHelena() {
        return buscar(usuarioRepository, usuario -> usuario.getNome().equals("Helena Prado"));
    }

    private Autorizacao buscarAutorizacao(String nome) {
        return buscar(autorizacaoRepository, autorizacao -> autorizacao.getNome().equals(nome));
    }
}