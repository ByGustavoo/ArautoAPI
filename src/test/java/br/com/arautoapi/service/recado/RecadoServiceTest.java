package br.com.arautoapi.service.recado;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.CategoriaRecado;
import br.com.arautoapi.exceptions.RecadoNaoEncontradoException;
import br.com.arautoapi.model.dto.recado.LeituraRecadosRequest;
import br.com.arautoapi.model.dto.recado.RecadoRequest;
import br.com.arautoapi.model.dto.recado.RecadoResolvidoResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.recado.RecadoRepository;
import br.com.arautoapi.util.DataUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class RecadoServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private RecadoRepository recadoRepository;

    @Autowired
    private RecadoService recadoService;

    @Test
    void listarEmAbertoTest() {
        var doMarcos = recadoService.listarEmAberto(logado("Marcos Ribeiro"));
        var daJoana = recadoService.listarEmAberto(logado("Joana Melo"));

        Assertions.assertEquals(3, doMarcos.size());
        Assertions.assertTrue(doMarcos.getFirst().lido());
        Assertions.assertFalse(daJoana.getFirst().lido());
        Assertions.assertEquals("Marcos Ribeiro", doMarcos.getFirst().autor());
        Assertions.assertEquals(CategoriaRecado.SEGURANCA, doMarcos.getFirst().categoria());
    }

    @Test
    void listarResolvidosTest() {
        var marcos = logado("Marcos Ribeiro");
        var dentro = salvarResolvido(DataUtil.inicioDoDia(DataUtil.hoje().minusDays(7)));
        var fora = salvarResolvido(DataUtil.inicioDoDia(DataUtil.hoje().minusDays(7)).minusSeconds(1));
        var agora = salvarResolvido(OffsetDateTime.now().plusMinutes(1));

        var resolvidos = recadoService.listarResolvidos(marcos).stream().map(RecadoResolvidoResponse::id).toList();

        Assertions.assertEquals(agora, resolvidos.getFirst());
        Assertions.assertTrue(resolvidos.contains(dentro));
        Assertions.assertFalse(resolvidos.contains(fora));
    }

    @Test
    void salvarTest() {
        acaoRepository.deleteAll();
        var recado = recadoService.salvar(recado(), logado("Helena Prado"));
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertTrue(recado.lido());
        Assertions.assertEquals("Helena Prado", recado.autor());
        Assertions.assertTrue(acao.getPessoas().isEmpty());
        Assertions.assertEquals("o próximo turno", acao.getAlvo());
        Assertions.assertEquals("Deixou um recado para", acao.getDescricao());
        Assertions.assertFalse(recadoService.listarEmAberto(logado("Marcos Ribeiro")).getFirst().lido());
    }

    @Test
    void marcarComoLidosTest() {
        var joana = logado("Joana Melo");
        var ids = recadoService.listarEmAberto(joana).stream().map(RecadoResponse::id).toList();

        recadoService.marcarComoLidos(new LeituraRecadosRequest(ids), joana);
        recadoService.marcarComoLidos(new LeituraRecadosRequest(ids), joana);
        recadoService.marcarComoLidos(new LeituraRecadosRequest(List.of()), joana);

        Assertions.assertTrue(recadoService.listarEmAberto(joana).stream().allMatch(RecadoResponse::lido));
        Assertions.assertTrue(recadoService.listarEmAberto(logado("Marcos Ribeiro")).stream().anyMatch(recado -> !recado.lido()));
        Assertions.assertThrows(RecadoNaoEncontradoException.class, () -> recadoService.marcarComoLidos(new LeituraRecadosRequest(List.of(ids.getFirst(), UUID.randomUUID())), joana));
    }

    @Test
    void resolverTest() {
        var id = recadoService.salvar(recado(), logado("Marcos Ribeiro")).id();
        acaoRepository.deleteAll();

        recadoService.resolver(id, logado("Joana Melo"));
        var resolvido = recadoService.resolver(id, logado("Helena Prado"));

        Assertions.assertFalse(resolvido.lido());
        Assertions.assertEquals(1, acaoRepository.count());
        Assertions.assertEquals("Joana Melo", resolvido.resolucao().por());
        Assertions.assertEquals("Marcos Ribeiro", buscar(acaoRepository, Acao.class::isInstance).getAlvo());
        Assertions.assertThrows(RecadoNaoEncontradoException.class, () -> recadoService.resolver(UUID.randomUUID(), logado("Joana Melo")));
    }

    @Test
    void reabrirTest() {
        var marcos = logado("Marcos Ribeiro");
        var id = recadoService.salvar(recado(), marcos).id();
        recadoService.resolver(id, marcos);
        acaoRepository.deleteAll();

        recadoService.reabrir(id, marcos);
        recadoService.reabrir(id, marcos);

        Assertions.assertEquals(1, acaoRepository.count());
        Assertions.assertEquals(id, recadoService.listarEmAberto(marcos).getFirst().id());
        Assertions.assertEquals("Reabriu o recado de", buscar(acaoRepository, Acao.class::isInstance).getDescricao());
        Assertions.assertThrows(RecadoNaoEncontradoException.class, () -> recadoService.reabrir(UUID.randomUUID(), marcos));
    }

    private UUID salvarResolvido(OffsetDateTime em) {
        var id = recadoService.salvar(recado(), logado("Marcos Ribeiro")).id();
        recadoService.resolver(id, logado("Marcos Ribeiro"));
        var recado = recadoRepository.findById(id).orElseThrow();
        recado.setResolucao(new Autoria(recado.getAutor(), em));
        recadoRepository.flush();

        return id;
    }

    private RecadoRequest recado() {
        return new RecadoRequest("O portão da garagem está demorando para fechar.", CategoriaRecado.MANUTENCAO);
    }
}