package br.com.arautoapi.service.preparacao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.exceptions.NomeRepetidoException;
import br.com.arautoapi.exceptions.PreparacaoIncompletaException;
import br.com.arautoapi.exceptions.SistemaJaPreparadoException;
import br.com.arautoapi.model.dto.preparacao.PreparacaoRequest;
import br.com.arautoapi.repository.condominio.CondominioRepository;
import br.com.arautoapi.repository.sessao.SessaoRepository;
import br.com.arautoapi.repository.turno.TurnoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class PreparacaoServiceTest extends AbstractTest {

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private SessaoRepository sessaoRepository;

    @Autowired
    private PreparacaoService preparacaoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CondominioRepository condominioRepository;

    @Test
    void foiPreparadoTest() {
        Assertions.assertTrue(preparacaoService.foiPreparado());

        esvaziar();
        Assertions.assertFalse(preparacaoService.foiPreparado());
    }

    @Test
    void salvarTest() {
        esvaziar();
        var sessao = preparacaoService.salvar(montar(List.of("Clara Nunes", "Davi Rocha"), List.of("José Lima")));

        var condominio = condominioRepository.findAll().getFirst();
        var usuarios = usuarioRepository.findByAtivoTrueOrderByOrdem();
        Assertions.assertTrue(sessao.preparado());
        Assertions.assertNull(sessao.usuario());
        Assertions.assertEquals(0, turnoRepository.count());
        Assertions.assertEquals("Residencial 21 de Abril", condominio.getNome());
        Assertions.assertEquals("Clara Nunes", condominio.getCadastradoPor().getNome());
        Assertions.assertEquals(3, usuarios.size());
        Assertions.assertEquals("Síndico", usuarios.getFirst().getCargo());
        Assertions.assertEquals("Porteiro", usuarios.getLast().getCargo());
        Assertions.assertEquals(PerfilUsuario.PORTEIRO, usuarios.getLast().getPerfil());
    }

    @Test
    void salvarDuasVezesTest() {
        Assertions.assertThrows(SistemaJaPreparadoException.class, () -> preparacaoService.salvar(montar(List.of("Clara Nunes"), List.of("José Lima"))));
    }

    @Test
    void salvarRecusadoTest() {
        esvaziar();

        Assertions.assertThrows(PreparacaoIncompletaException.class, () -> preparacaoService.salvar(montar(List.of(), List.of("José Lima"))));
        Assertions.assertThrows(PreparacaoIncompletaException.class, () -> preparacaoService.salvar(montar(List.of("Clara Nunes"), null)));
        Assertions.assertThrows(NomeRepetidoException.class, () -> preparacaoService.salvar(montar(List.of("José Lima"), List.of(" jose lima"))));
        Assertions.assertEquals(0, usuarioRepository.count());
    }

    private PreparacaoRequest montar(List<String> sindicos, List<String> porteiros) {
        return new PreparacaoRequest("Residencial 21 de Abril", sindicos, porteiros);
    }

    private void esvaziar() {
        turnoRepository.deleteAll();
        sessaoRepository.deleteAll();
        condominioRepository.deleteAll();
        usuarioRepository.deleteAll();
        usuarioRepository.flush();
    }
}