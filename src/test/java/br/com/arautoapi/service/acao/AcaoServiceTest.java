package br.com.arautoapi.service.acao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AcaoServiceTest extends AbstractTest {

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
}