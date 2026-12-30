package br.com.arautoapi.service.condominio;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.model.dto.condominio.CondominioRequest;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.repository.acao.AcaoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class CondominioServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private CondominioService condominioService;

    @Test
    void buscarTest() {
        Assertions.assertEquals("Residencial Jardim das Acácias", condominioService.buscar().orElseThrow().nome());
    }

    @Test
    void atualizarTest() {
        acaoRepository.deleteAll();

        var condominio = condominioService.atualizar(new CondominioRequest("Residencial Aurora"), logado("Helena Prado"));
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertEquals("Helena Prado", condominio.mudanca().por());
        Assertions.assertEquals("Residencial Aurora", acao.getAlvo());
        Assertions.assertEquals("Mudou o nome do condomínio de Residencial Jardim das Acácias para", acao.getDescricao());
        Assertions.assertEquals(List.of("Residencial Aurora", "Residencial Jardim das Acácias"), acao.getPessoas());
    }

    @Test
    void atualizarSemMudarTest() {
        acaoRepository.deleteAll();

        var condominio = condominioService.atualizar(new CondominioRequest(" Residencial Jardim  das Acácias"), logado("Helena Prado"));

        Assertions.assertNull(condominio.mudanca());
        Assertions.assertEquals(0, acaoRepository.count());
    }

    @Test
    void atualizarSemPermissaoTest() {
        Assertions.assertThrows(PermissaoNegadaException.class, () -> condominioService.atualizar(new CondominioRequest("Residencial Aurora"), logado("Marcos Ribeiro")));
    }
}