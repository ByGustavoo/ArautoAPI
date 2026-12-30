package br.com.arautoapi.service.acao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.acao.AcaoResponse;
import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.util.DataUtil;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.List;

@SpringBootTest
class AcaoServiceTest extends AbstractTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private AcaoService acaoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void salvarTest() {
        var helena = buscar(usuarioRepository, usuario -> usuario.getNome().equals("Helena Prado"));
        var acaoDTO = AcaoDTO.sobrePessoa(TipoAcao.CADASTRO, "Desativou o acesso de", "Otto Lins");

        Assertions.assertDoesNotThrow(() -> acaoService.salvar(acaoDTO, helena));
    }

    @Test
    void buscarTest() {
        acaoRepository.deleteAll();
        salvarEm("Primeiro dia", DataUtil.inicioDoDia(DataUtil.hoje().minusDays(3)));
        salvarEm("Último dia", DataUtil.inicioDoDia(DataUtil.hoje().minusDays(1)).minusSeconds(1));
        salvarEm("Antes", DataUtil.inicioDoDia(DataUtil.hoje().minusDays(3)).minusSeconds(1));
        salvarEm("Depois", DataUtil.inicioDoDia(DataUtil.hoje().minusDays(1)));

        var registro = acaoService.buscar(new PeriodoDTO(DataUtil.hoje().minusDays(3), DataUtil.hoje().minusDays(2)));

        Assertions.assertNull(registro.acoes().getFirst().importacao());
        Assertions.assertEquals("Helena Prado", registro.acoes().getFirst().por());
        Assertions.assertEquals(usuarioRepository.count(), registro.usuarios().size());
        Assertions.assertTrue(registro.usuarios().stream().anyMatch(usuario -> !usuario.ativo()));
        Assertions.assertEquals(List.of("Último dia", "Primeiro dia"), registro.acoes().stream().map(AcaoResponse::alvo).toList());
    }

    private void salvarEm(String alvo, OffsetDateTime em) {
        acaoService.salvar(AcaoDTO.sobrePessoa(TipoAcao.CADASTRO, "Criou o usuário de", alvo), buscar(usuarioRepository, usuario -> usuario.getNome().equals("Helena Prado")));
        entityManager.flush();
        entityManager.createNativeQuery("UPDATE arauto.acoes SET data_criacao = :em WHERE alvo = :alvo")
                .setParameter("em", em)
                .setParameter("alvo", alvo)
                .executeUpdate();
        entityManager.clear();
    }
}